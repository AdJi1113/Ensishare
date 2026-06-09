package fr.ensisa.ensishare.ai.manager;

import android.util.Log;

import fr.ensisa.ensishare.ai.callback.AIResultCallback;
import fr.ensisa.ensishare.ai.exception.AIProviderException;
import fr.ensisa.ensishare.ai.exception.AllProvidersUnavailableException;
import fr.ensisa.ensishare.ai.model.AIRequest;
import fr.ensisa.ensishare.ai.model.AIResponse;
import fr.ensisa.ensishare.ai.provider.AIProvider;

/**
 * Unique entry point for AI calls. The rest of the application never selects
 * a concrete provider and therefore remains independent from Groq and Gemini.
 */
public final class AIProviderManager {

    private static final String TAG = "AIProviderManager";

    private final AIProvider primaryProvider;
    private final AIProvider fallbackProvider;

    public AIProviderManager(AIProvider primaryProvider, AIProvider fallbackProvider) {
        this.primaryProvider = primaryProvider;
        this.fallbackProvider = fallbackProvider;
    }

    public void generate(AIRequest request, AIResultCallback callback) {
        if (!primaryProvider.isConfigured()) {
            Log.w(TAG, primaryProvider.getName()
                    + " n'est pas configuré. Utilisation directe de "
                    + fallbackProvider.getName());
            useFallback(request, callback, null);
            return;
        }

        Log.i(TAG, "Requête envoyée au fournisseur principal: "
                + primaryProvider.getName());
        primaryProvider.generate(request, new AIResultCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                Log.i(TAG, "Réponse reçue depuis " + response.getProviderName());
                callback.onSuccess(response);
            }

            @Override
            public void onError(AIProviderException error) {
                Log.w(
                        TAG,
                        primaryProvider.getName()
                                + " a échoué: "
                                + error.getErrorType()
                                + " (HTTP "
                                + error.getStatusCode()
                                + ")"
                );

                if (error.isFallbackAllowed()) {
                    useFallback(request, callback, error);
                } else {
                    callback.onError(error);
                }
            }
        });
    }

    private void useFallback(
            AIRequest request,
            AIResultCallback callback,
            AIProviderException primaryError
    ) {
        if (!fallbackProvider.isConfigured()) {
            Log.e(TAG, "Aucun fournisseur IA secondaire n'est configuré.");
            callback.onError(new AllProvidersUnavailableException(primaryError));
            return;
        }

        Log.i(TAG, "Bascule automatique vers " + fallbackProvider.getName());
        fallbackProvider.generate(request, new AIResultCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                Log.i(TAG, "Réponse de secours reçue depuis "
                        + response.getProviderName());
                callback.onSuccess(response);
            }

            @Override
            public void onError(AIProviderException error) {
                Log.e(
                        TAG,
                        "Le fournisseur secondaire "
                                + fallbackProvider.getName()
                                + " a échoué: "
                                + error.getErrorType()
                                + " (HTTP "
                                + error.getStatusCode()
                                + ")"
                );
                callback.onError(new AllProvidersUnavailableException(error));
            }
        });
    }
}
