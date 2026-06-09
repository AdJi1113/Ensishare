package fr.ensisa.ensishare.ai.model;

public final class AIResponse {

    private final String text;
    private final String providerName;
    private final boolean truncated;

    public AIResponse(String text, String providerName, boolean truncated) {
        this.text = text;
        this.providerName = providerName;
        this.truncated = truncated;
    }

    public String getText() {
        return text;
    }

    public String getProviderName() {
        return providerName;
    }

    public boolean isTruncated() {
        return truncated;
    }
}
