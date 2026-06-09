package fr.ensisa.ensishare.ai.exception;

public final class AllProvidersUnavailableException extends AIProviderException {

    public AllProvidersUnavailableException(Throwable cause) {
        super(
                "AIProviderManager",
                AIErrorType.UNAVAILABLE,
                "Tous les services IA sont temporairement indisponibles ou leurs quotas sont atteints. Réessaie plus tard.",
                false,
                cause
        );
    }
}
