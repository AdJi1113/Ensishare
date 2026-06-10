package fr.ensisa.ensishare.ai.exception;

public class AIProviderException extends Exception {

    private final String providerName;
    private final AIErrorType errorType;
    private final int statusCode;
    private final boolean fallbackAllowed;
    private final long retryAfterMillis;

    public AIProviderException(
            String providerName,
            AIErrorType errorType,
            String message,
            int statusCode,
            boolean fallbackAllowed
    ) {
        super(message);
        this.providerName = providerName;
        this.errorType = errorType;
        this.statusCode = statusCode;
        this.fallbackAllowed = fallbackAllowed;
        this.retryAfterMillis = -1L;
    }

    public AIProviderException(
            String providerName,
            AIErrorType errorType,
            String message,
            int statusCode,
            boolean fallbackAllowed,
            long retryAfterMillis
    ) {
        super(message);
        this.providerName = providerName;
        this.errorType = errorType;
        this.statusCode = statusCode;
        this.fallbackAllowed = fallbackAllowed;
        this.retryAfterMillis = retryAfterMillis;
    }

    public AIProviderException(
            String providerName,
            AIErrorType errorType,
            String message,
            boolean fallbackAllowed,
            Throwable cause
    ) {
        super(message, cause);
        this.providerName = providerName;
        this.errorType = errorType;
        this.statusCode = -1;
        this.fallbackAllowed = fallbackAllowed;
        this.retryAfterMillis = -1L;
    }

    public String getProviderName() {
        return providerName;
    }

    public AIErrorType getErrorType() {
        return errorType;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isFallbackAllowed() {
        return fallbackAllowed;
    }

    public long getRetryAfterMillis() {
        return retryAfterMillis;
    }
}
