package fr.ensisa.ensishare.ai.exception;

public class AIProviderException extends Exception {

    private final String providerName;
    private final AIErrorType errorType;
    private final int statusCode;
    private final boolean fallbackAllowed;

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
}
