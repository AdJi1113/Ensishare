package fr.ensisa.ensishare.ai.exception;

public final class AllProvidersUnavailableException extends AIProviderException {

    public AllProvidersUnavailableException(Throwable cause) {
        super(
                "AIProviderManager",
                AIErrorType.UNAVAILABLE,
                "EnsiMini est très sollicité pour le moment. Réessaie dans quelques secondes.",
                false,
                cause
        );
    }
}
