package fr.ensisa.ensishare.ai.provider;

import fr.ensisa.ensishare.ai.callback.AIResultCallback;
import fr.ensisa.ensishare.ai.model.AIRequest;

public interface AIProvider {
    String getName();

    boolean isConfigured();

    void generate(AIRequest request, AIResultCallback callback);
}
