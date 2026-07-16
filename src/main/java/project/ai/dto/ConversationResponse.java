package project.ai.dto;

import java.time.Instant;

public record ConversationResponse(
        String sessionId,
        String companionName,
        String message,
        Instant createdAt
) {
}