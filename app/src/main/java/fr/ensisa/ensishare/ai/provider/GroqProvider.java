package fr.ensisa.ensishare.ai.provider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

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

    private final OkHttpClient httpClient;
    private final String apiKey;

    public GroqProvider(OkHttpClient httpClient, String apiKey) {
        this.httpClient = httpClient;
        this.apiKey = cleanKey(apiKey);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    @Override
    public void generate(AIRequest aiRequest, AIResultCallback callback) {
        if (!isConfigured()) {
            callback.onError(new AIProviderException(
                    NAME,
                    AIErrorType.CONFIGURATION,
                    "La clé Groq est absente.",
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
                    "Impossible de préparer la requête Groq.",
                    false,
                    error
            ));
            return;
        }

        Request request = new Request.Builder()
                .url(URL)
                .header("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(requestJson, JSON))
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onError(new AIProviderException(
                        NAME,
                        AIErrorType.NETWORK,
                        "Groq est inaccessible à cause d'une erreur réseau.",
                        true,
                        error
                ));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (response) {
                    String body = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        callback.onError(
                                ProviderErrorParser.fromHttp(NAME, response.code(), body)
                        );
                        return;
                    }

                    try {
                        callback.onSuccess(readResponse(body));
                    } catch (JSONException error) {
                        callback.onError(new AIProviderException(
                                NAME,
                                AIErrorType.EMPTY_RESPONSE,
                                "La réponse de Groq n'a pas pu être lue.",
                                false,
                                error
                        ));
                    }
                }
            }
        });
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

    private String cleanKey(String value) {
        return value == null ? "" : value.trim().replace("\"", "");
    }
}
