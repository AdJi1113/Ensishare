package fr.ensisa.ensishare.ai.callback;

import fr.ensisa.ensishare.ai.exception.AIProviderException;
import fr.ensisa.ensishare.ai.model.AIResponse;

public interface AIResultCallback {
    void onSuccess(AIResponse response);

    void onError(AIProviderException error);
}
