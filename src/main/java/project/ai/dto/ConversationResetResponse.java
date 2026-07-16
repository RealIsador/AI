package project.ai.dto;

public record ConversationResetResponse(
        String sessionId,
        boolean cleared,
        String message
) {
}