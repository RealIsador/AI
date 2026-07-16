package project.ai.model;

import java.time.Instant;

public record ChatMessage(
        MessageRole role,
        String content,
        Instant createdAt
) {

    public static ChatMessage user(String content) {
        return new ChatMessage(
                MessageRole.USER,
                content,
                Instant.now()
        );
    }

    public static ChatMessage assistant(String content) {
        return new ChatMessage(
                MessageRole.ASSISTANT,
                content,
                Instant.now()
        );
    }
}