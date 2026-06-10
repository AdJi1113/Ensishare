package fr.ensisa.ensishare.ai.provider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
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

public final class GeminiProvider implements AIProvider {

    private static final String NAME = "Gemini";
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + AIConfig.GEMINI_MODEL
                    + ":generateContent";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final long RATE_LIMIT_COOLDOWN_MS = 60_000L;
    private static final long INVALID_KEY_COOLDOWN_MS = 24L * 60L * 60L * 1_000L;

    private final OkHttpClient httpClient;
    private final List<String> apiKeys;
    private final AtomicInteger nextKeyIndex;
    private final AtomicLongArray keyCooldownUntil;

    public GeminiProvider(OkHttpClient httpClient, List<String> apiKeys) {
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
    public void generate(AIRequest request, AIResultCallback callback) {
        if (!isConfigured()) {
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.CONFIGURATION,
                    "Aucune clé Gemini n'est configurée.",
                    -1,
                    false
            ));
            return;
        }

        final String requestJson;
        try {
            requestJson = createRequestJson(request).toString();
        } catch (JSONException error) {
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.INVALID_REQUEST,
                    "Impossible de préparer la requête Gemini.",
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
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.QUOTA_EXCEEDED,
                    "Toutes les clés Gemini ont atteint leur limite ou ont été refusées.",
                    false,
                    previousError
            ));
            return;
        }

        int keyIndex = (startIndex + attempt) % apiKeys.size();
        if (keyCooldownUntil.get(keyIndex) > System.currentTimeMillis()) {
            tryKey(requestJson, startIndex, attempt + 1, callback, previousError);
            return;
        }

        Request request = new Request.Builder()
                .url(URL)
                .header("x-goog-api-key", apiKeys.get(keyIndex))
                .post(RequestBody.create(requestJson, JSON))
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onError(new AIProviderException(
                        NAME,
                        AIErrorType.NETWORK,
                        "Gemini est inaccessible à cause d'une erreur réseau.",
                        false,
                        error
                ));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (response) {
                    String body = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        AIProviderException error =
                                ProviderErrorParser.fromHttp(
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
                                "La réponse de Gemini n'a pas pu être lue.",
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
        JSONObject systemInstruction = new JSONObject()
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", request.getSystemInstruction())
                ));

        JSONArray contents = new JSONArray();
        for (AIMessage message : request.getHistory()) {
            contents.put(createContent(
                    message.getRole() == AIMessage.Role.USER ? "user" : "model",
                    message.getContent()
            ));
        }
        contents.put(createContent("user", request.getUserMessage()));

        JSONObject generationConfig = new JSONObject()
                .put("temperature", request.getTemperature())
                .put("maxOutputTokens", request.getMaxOutputTokens());

        return new JSONObject()
                .put("system_instruction", systemInstruction)
                .put("contents", contents)
                .put("generationConfig", generationConfig);
    }

    private JSONObject createContent(String role, String text) throws JSONException {
        return new JSONObject()
                .put("role", role)
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", text)
                ));
    }

    private AIResponse readResponse(String body) throws JSONException {
        JSONObject candidate = new JSONObject(body)
                .getJSONArray("candidates")
                .getJSONObject(0);
        JSONArray parts = candidate
                .getJSONObject("content")
                .getJSONArray("parts");

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            String part = parts.getJSONObject(i).optString("text");
            if (!part.isEmpty()) {
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(part);
            }
        }

        if (text.length() == 0) {
            throw new JSONException("Empty Gemini response");
        }

        boolean truncated = "MAX_TOKENS".equals(candidate.optString("finishReason"));
        return new AIResponse(text.toString().trim(), NAME, truncated);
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
