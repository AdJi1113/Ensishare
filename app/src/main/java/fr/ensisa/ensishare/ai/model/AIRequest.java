package fr.ensisa.ensishare.ai.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AIRequest {

    private final String systemInstruction;
    private final String userMessage;
    private final List<AIMessage> history;
    private final double temperature;
    private final int maxOutputTokens;

    public AIRequest(
            String systemInstruction,
            String userMessage,
            List<AIMessage> history,
            double temperature,
            int maxOutputTokens
    ) {
        this.systemInstruction = systemInstruction;
        this.userMessage = userMessage;
        this.history = Collections.unmodifiableList(new ArrayList<>(history));
        this.temperature = temperature;
        this.maxOutputTokens = maxOutputTokens;
    }

    public String getSystemInstruction() {
        return systemInstruction;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public List<AIMessage> getHistory() {
        return history;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getMaxOutputTokens() {
        return maxOutputTokens;
    }
}
