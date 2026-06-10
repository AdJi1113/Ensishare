package fr.ensisa.ensishare.ai.provider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLongArray;

import fr.ensisa.ensishare.ai.callback.AIResultCallback;
import fr.ensisa.ensishare.ai.config.AIConfig;
import fr.ensisa.ensishare.ai.exception.AIErrorType;
import fr.ensisa.ensishare.ai.exception.AIProviderException;
import fr.ensisa.ensishare.ai.model.AIMessage;
import fr.ensisa.ensishare.ai.model.AIRequest;
import fr.ensisa.ensishare.ai.model.AIResponse;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class GroqProvider implements AIProvider {

    private static final String NAME = "Groq";
    private static final String URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final long RATE_LIMIT_COOLDOWN_MS = 60_000L;
    private static final long INVALID_KEY_COOLDOWN_MS = 24L * 60L * 60L * 1_000L;

    private final OkHttpClient httpClient;
    private final List<String> apiKeys;
    private final AtomicInteger nextKeyIndex;
    private final AtomicLongArray keyCooldownUntil;

    public GroqProvider(OkHttpClient httpClient, String apiKey) {
        this(httpClient, Collections.singletonList(apiKey));
    }

    public GroqProvider(OkHttpClient httpClient, List<String> apiKeys) {
        this.httpClient = httpClient;
        this.apiKeys = sanitizeKeys(apiKeys);
        this.nextKeyIndex = new AtomicInteger(randomStartIndex(this.apiKeys.size()));
        this.keyCooldownUntil = new AtomicLongArray(this.apiKeys.size());
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean isConfigured() {
        return !apiKeys.isEmpty();
    }

    @Override
    public void generate(AIRequest aiRequest, AIResultCallback callback) {
        if (!isConfigured()) {
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.CONFIGURATION,
                    "Aucune cle Groq n'est configuree.",
                    -1,
                    true
            ));
            return;
        }

        final String requestJson;
        try {
            requestJson = createRequestJson(aiRequest).toString();
        } catch (JSONException error) {
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.INVALID_REQUEST,
                    "Impossible de preparer la requete Groq.",
                    false,
                    error
            ));
            return;
        }

        int startIndex = Math.floorMod(nextKeyIndex.getAndIncrement(), apiKeys.size());
        tryKey(requestJson, startIndex, 0, callback, null);
    }

    private void tryKey(
            String requestJson,
            int startIndex,
            int attempt,
            AIResultCallback callback,
            AIProviderException previousError
    ) {
        if (attempt >= apiKeys.size()) {
            if (previousError != null) {
                callback.onError(new AIProviderException(
                        NAME,
                        previousError.getErrorType(),
                        previousError.getMessage(),
                        previousError.getStatusCode(),
                        true,
                        previousError.getRetryAfterMillis()
                ));
            } else {
                callback.onError(new AIProviderException(
                        NAME,
                        AIErrorType.RATE_LIMIT,
                        "Toutes les cles Groq sont temporairement indisponibles.",
                        429,
                        true
                ));
            }
            return;
        }

        int keyIndex = (startIndex + attempt) % apiKeys.size();
        if (keyCooldownUntil.get(keyIndex) > System.currentTimeMillis()) {
            tryKey(requestJson, startIndex, attempt + 1, callback, previousError);
            return;
        }

        Request request = new Request.Builder()
                .url(URL)
                .header("Authorization", "Bearer " + apiKeys.get(keyIndex))
                .post(RequestBody.create(requestJson, JSON))
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onError(new AIProviderException(
                        NAME,
                        AIErrorType.NETWORK,
                        "Groq est inaccessible a cause d'une erreur reseau.",
                        true,
                        error
                ));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (response) {
                    String body = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        AIProviderException error = ProviderErrorParser.fromHttp(
                                NAME,
                                response.code(),
                                body,
                                response.header("Retry-After")
                        );
                        if (shouldRotateKey(error)) {
                            keyCooldownUntil.set(
                                    keyIndex,
                                    System.currentTimeMillis() + cooldownFor(error)
                            );
                            tryKey(
                                    requestJson,
                                    startIndex,
                                    attempt + 1,
                                    callback,
                                    error
                            );
                        } else {
                            callback.onError(error);
                        }
                        return;
                    }

                    keyCooldownUntil.set(keyIndex, 0L);
                    try {
                        callback.onSuccess(readResponse(body));
                    } catch (JSONException error) {
                        callback.onError(new AIProviderException(
                                NAME,
                                AIErrorType.EMPTY_RESPONSE,
                                "La reponse de Groq n'a pas pu etre lue.",
                                false,
                                error
                        ));
                    }
                }
            }
        });
    }

    private boolean shouldRotateKey(AIProviderException error) {
        return error.getErrorType() == AIErrorType.RATE_LIMIT
                || error.getErrorType() == AIErrorType.QUOTA_EXCEEDED
                || error.getErrorType() == AIErrorType.AUTHENTICATION;
    }

    private long cooldownFor(AIProviderException error) {
        if (error.getErrorType() == AIErrorType.AUTHENTICATION) {
            return INVALID_KEY_COOLDOWN_MS;
        }
        return Math.max(RATE_LIMIT_COOLDOWN_MS, error.getRetryAfterMillis());
    }

    private JSONObject createRequestJson(AIRequest request) throws JSONException {
        JSONArray messages = new JSONArray();
        messages.put(createMessage("system", request.getSystemInstruction()));

        for (AIMessage message : request.getHistory()) {
            messages.put(createMessage(
                    message.getRole() == AIMessage.Role.USER ? "user" : "assistant",
                    message.getContent()
            ));
        }
        messages.put(createMessage("user", request.getUserMessage()));

        return new JSONObject()
                .put("model", AIConfig.GROQ_MODEL)
                .put("messages", messages)
                .put("temperature", request.getTemperature())
                .put("max_tokens", request.getMaxOutputTokens());
    }

    private JSONObject createMessage(String role, String content) throws JSONException {
        return new JSONObject()
                .put("role", role)
                .put("content", content);
    }

    private AIResponse readResponse(String body) throws JSONException {
        JSONObject choice = new JSONObject(body)
                .getJSONArray("choices")
                .getJSONObject(0);
        String text = choice.getJSONObject("message").optString("content").trim();
        if (text.isEmpty()) {
            throw new JSONException("Empty Groq response");
        }

        boolean truncated = "length".equalsIgnoreCase(choice.optString("finish_reason"));
        return new AIResponse(text, NAME, truncated);
    }

    private List<String> sanitizeKeys(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }

        for (String value : values) {
            String key = value == null ? "" : value.trim().replace("\"", "");
            if (!key.isEmpty() && !result.contains(key)) {
                result.add(key);
            }
        }
        return result;
    }

    private int randomStartIndex(int keyCount) {
        return keyCount > 1 ? ThreadLocalRandom.current().nextInt(keyCount) : 0;
    }
}
