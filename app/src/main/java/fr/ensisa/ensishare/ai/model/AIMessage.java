package fr.ensisa.ensishare.ai.model;

public final class AIMessage {

    public enum Role {
        USER,
        ASSISTANT
    }

    private final Role role;
    private final String content;

    public AIMessage(Role role, String content) {
        this.role = role;
        this.content = content;
    }

    public Role getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}
