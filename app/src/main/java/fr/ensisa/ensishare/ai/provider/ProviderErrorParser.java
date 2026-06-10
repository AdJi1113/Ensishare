package fr.ensisa.ensishare.ai.provider;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

import fr.ensisa.ensishare.ai.exception.AIErrorType;
import fr.ensisa.ensishare.ai.exception.AIProviderException;

final class ProviderErrorParser {

    private ProviderErrorParser() {
    }

    static AIProviderException fromHttp(
            String providerName,
            int statusCode,
            String responseBody
    ) {
        return fromHttp(providerName, statusCode, responseBody, null);
    }

    static AIProviderException fromHttp(
            String providerName,
            int statusCode,
            String responseBody,
            String retryAfterHeader
    ) {
        String apiMessage = extractMessage(responseBody);
        String normalized = apiMessage.toLowerCase(Locale.ROOT);

        if (statusCode == 429 || containsRateLimit(normalized)) {
            AIErrorType type = normalized.contains("quota")
                    ? AIErrorType.QUOTA_EXCEEDED
                    : AIErrorType.RATE_LIMIT;
            return new AIProviderException(
                    providerName,
                    type,
                    apiMessage,
                    statusCode,
                    true,
                    parseRetryAfterMillis(retryAfterHeader)
            );
        }

        if (statusCode == 401 || statusCode == 403) {
            return new AIProviderException(
                    providerName,
                    AIErrorType.AUTHENTICATION,
                    apiMessage,
                    statusCode,
                    false
            );
        }

        if (statusCode == 400 || statusCode == 404 || statusCode == 422) {
            return new AIProviderException(
                    providerName,
                    AIErrorType.INVALID_REQUEST,
                    apiMessage,
                    statusCode,
                    false
            );
        }

        if (statusCode == 408
                || statusCode == 424
                || statusCode == 498
                || statusCode >= 500) {
            return new AIProviderException(
                    providerName,
                    AIErrorType.UNAVAILABLE,
                    apiMessage,
                    statusCode,
                    true
            );
        }

        return new AIProviderException(
                providerName,
                AIErrorType.UNKNOWN,
                apiMessage,
                statusCode,
                false
        );
    }

    private static long parseRetryAfterMillis(String value) {
        if (value == null || value.trim().isEmpty()) {
            return -1L;
        }

        try {
            return Math.max(0L, Long.parseLong(value.trim()) * 1_000L);
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    private static boolean containsRateLimit(String message) {
        return message.contains("quota")
                || message.contains("rate limit")
                || message.contains("rate_limit")
                || message.contains("resource exhausted")
                || message.contains("resource_exhausted")
                || message.contains("too many requests");
    }

    private static String extractMessage(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return "Le fournisseur IA a retourné une erreur sans détail.";
        }

        try {
            JSONObject error = new JSONObject(responseBody).optJSONObject("error");
            if (error != null) {
                String message = error.optString("message");
                if (!message.isEmpty()) {
                    return message;
                }
            }
        } catch (JSONException ignored) {
            // Certains services peuvent renvoyer une page texte en cas de panne.
        }

        return responseBody.length() > 300
                ? responseBody.substring(0, 300)
                : responseBody;
    }
}
