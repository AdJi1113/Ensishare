package fr.ensisa.ensishare.ai.exception;

public enum AIErrorType {
    RATE_LIMIT,
    QUOTA_EXCEEDED,
    NETWORK,
    UNAVAILABLE,
    AUTHENTICATION,
    INVALID_REQUEST,
    CONFIGURATION,
    EMPTY_RESPONSE,
    UNKNOWN
}
