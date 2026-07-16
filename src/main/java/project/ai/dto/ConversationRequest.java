package project.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConversationRequest(

        @NotBlank(message = "The session ID must not be empty.")
        @Size(max = 100, message = "The session ID must not exceed 100 characters.")
        String sessionId,

        @NotBlank(message = "The message must not be empty.")
        @Size(max = 10_000, message = "The message must not exceed 10,000 characters.")
        String message
) {
}