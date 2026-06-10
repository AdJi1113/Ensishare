package fr.ensisa.ensishare.ai.manager;

import android.util.Log;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import fr.ensisa.ensishare.ai.callback.AIResultCallback;
import fr.ensisa.ensishare.ai.exception.AIErrorType;
import fr.ensisa.ensishare.ai.exception.AIProviderException;
import fr.ensisa.ensishare.ai.exception.AllProvidersUnavailableException;
import fr.ensisa.ensishare.ai.model.AIRequest;
import fr.ensisa.ensishare.ai.model.AIResponse;
import fr.ensisa.ensishare.ai.provider.AIProvider;

/**
 * Point d'entree unique des appels IA.
 *
 * Le manager limite les appels simultanes, gere les retries temporaires et
 * bascule vers le fournisseur secondaire sans exposer Groq ou Gemini au reste
 * de l'application.
 */
public final class AIProviderManager {

    private static final String TAG = "AIProviderManager";
    private static final int MAX_CONCURRENT_REQUESTS = 2;
    private static final int MAX_RETRIES_PER_PROVIDER = 1;
    private static final long DEFAULT_RETRY_DELAY_MS = 1_000L;
    private static final long PROVIDER_COOLDOWN_MS = 30_000L;

    private final AIProvider primaryProvider;
    private final AIProvider fallbackProvider;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();
    private final Queue<PendingRequest> pendingRequests = new ArrayDeque<>();
    private final AtomicLong primaryCooldownUntil = new AtomicLong(0L);
    private final AtomicLong fallbackCooldownUntil = new AtomicLong(0L);
    private int activeRequests;

    public AIProviderManager(AIProvider primaryProvider, AIProvider fallbackProvider) {
        this.primaryProvider = primaryProvider;
        this.fallbackProvider = fallbackProvider;
    }

    public void generate(AIRequest request, AIResultCallback callback) {
        synchronized (pendingRequests) {
            pendingRequests.offer(new PendingRequest(request, callback));
            Log.i(TAG, "Requete ajoutee a la file. En attente: " + pendingRequests.size());
            dispatchNextLocked();
        }
    }

    private void dispatchNextLocked() {
        while (activeRequests < MAX_CONCURRENT_REQUESTS && !pendingRequests.isEmpty()) {
            PendingRequest pendingRequest = pendingRequests.poll();
            activeRequests++;
            Log.i(TAG, "Traitement IA demarre. Appels actifs: " + activeRequests);
            execute(pendingRequest);
        }
    }

    private void execute(PendingRequest pendingRequest) {
        AIResultCallback terminalCallback = new AIResultCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                try {
                    pendingRequest.callback.onSuccess(response);
                } finally {
                    finishRequest();
                }
            }

            @Override
            public void onError(AIProviderException error) {
                try {
                    pendingRequest.callback.onError(error);
                } finally {
                    finishRequest();
                }
            }
        };

        if (isCoolingDown(primaryCooldownUntil)) {
            Log.w(TAG, primaryProvider.getName()
                    + " est en cooldown. Utilisation de "
                    + fallbackProvider.getName());
            useFallback(pendingRequest.request, terminalCallback, null);
            return;
        }

        if (!primaryProvider.isConfigured()) {
            Log.w(TAG, primaryProvider.getName()
                    + " n'est pas configure. Utilisation de "
                    + fallbackProvider.getName());
            useFallback(pendingRequest.request, terminalCallback, null);
            return;
        }

        Log.i(TAG, "Requete envoyee au fournisseur principal: "
                + primaryProvider.getName());
        callProvider(
                primaryProvider,
                pendingRequest.request,
                MAX_RETRIES_PER_PROVIDER,
                new AIResultCallback() {
                    @Override
                    public void onSuccess(AIResponse response) {
                        primaryCooldownUntil.set(0L);
                        Log.i(TAG, "Reponse recue depuis " + response.getProviderName());
                        terminalCallback.onSuccess(response);
                    }

                    @Override
                    public void onError(AIProviderException error) {
                        Log.w(TAG, primaryProvider.getName()
                                + " a echoue: " + error.getErrorType()
                                + " (HTTP " + error.getStatusCode() + ")");

                        if (error.isFallbackAllowed()) {
                            startCooldown(primaryCooldownUntil, primaryProvider.getName());
                            useFallback(pendingRequest.request, terminalCallback, error);
                        } else {
                            terminalCallback.onError(error);
                        }
                    }
                }
        );
    }

    private void useFallback(
            AIRequest request,
            AIResultCallback callback,
            AIProviderException primaryError
    ) {
        if (isCoolingDown(fallbackCooldownUntil)) {
            Log.e(TAG, fallbackProvider.getName() + " est encore en cooldown.");
            callback.onError(new AllProvidersUnavailableException(primaryError));
            return;
        }

        if (!fallbackProvider.isConfigured()) {
            Log.e(TAG, "Aucun fournisseur IA secondaire n'est configure.");
            callback.onError(new AllProvidersUnavailableException(primaryError));
            return;
        }

        Log.i(TAG, "Bascule automatique vers " + fallbackProvider.getName());
        callProvider(
                fallbackProvider,
                request,
                MAX_RETRIES_PER_PROVIDER,
                new AIResultCallback() {
                    @Override
                    public void onSuccess(AIResponse response) {
                        fallbackCooldownUntil.set(0L);
                        Log.i(TAG, "Reponse de secours recue depuis "
                                + response.getProviderName());
                        callback.onSuccess(response);
                    }

                    @Override
                    public void onError(AIProviderException error) {
                        Log.e(TAG, fallbackProvider.getName()
                                + " a echoue: " + error.getErrorType()
                                + " (HTTP " + error.getStatusCode() + ")");
                        if (isTemporary(error)) {
                            startCooldown(fallbackCooldownUntil, fallbackProvider.getName());
                        }
                        callback.onError(new AllProvidersUnavailableException(error));
                    }
                }
        );
    }

    private void callProvider(
            AIProvider provider,
            AIRequest request,
            int retriesRemaining,
            AIResultCallback callback
    ) {
        provider.generate(request, new AIResultCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                callback.onSuccess(response);
            }

            @Override
            public void onError(AIProviderException error) {
                if (retriesRemaining <= 0 || !isTemporary(error)) {
                    callback.onError(error);
                    return;
                }

                long delayMs = error.getRetryAfterMillis() > 0
                        ? error.getRetryAfterMillis()
                        : DEFAULT_RETRY_DELAY_MS;
                delayMs = Math.min(delayMs, 10_000L);
                Log.w(TAG, "Nouvel essai avec " + provider.getName()
                        + " dans " + delayMs + " ms");
                scheduler.schedule(
                        () -> callProvider(
                                provider,
                                request,
                                retriesRemaining - 1,
                                callback
                        ),
                        delayMs,
                        TimeUnit.MILLISECONDS
                );
            }
        });
    }

    private boolean isTemporary(AIProviderException error) {
        AIErrorType type = error.getErrorType();
        return type == AIErrorType.RATE_LIMIT
                || type == AIErrorType.QUOTA_EXCEEDED
                || type == AIErrorType.NETWORK
                || type == AIErrorType.UNAVAILABLE;
    }

    private boolean isCoolingDown(AtomicLong cooldownUntil) {
        return cooldownUntil.get() > System.currentTimeMillis();
    }

    private void startCooldown(AtomicLong cooldownUntil, String providerName) {
        cooldownUntil.set(System.currentTimeMillis() + PROVIDER_COOLDOWN_MS);
        Log.w(TAG, providerName + " place en cooldown pendant "
                + PROVIDER_COOLDOWN_MS + " ms");
    }

    private void finishRequest() {
        synchronized (pendingRequests) {
            activeRequests = Math.max(0, activeRequests - 1);
            Log.i(TAG, "Traitement IA termine. Appels actifs: " + activeRequests);
            dispatchNextLocked();
        }
    }

    private static final class PendingRequest {
        private final AIRequest request;
        private final AIResultCallback callback;

        private PendingRequest(AIRequest request, AIResultCallback callback) {
            this.request = request;
            this.callback = callback;
        }
    }
}
