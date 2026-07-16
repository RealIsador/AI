package project.ai.provider;

import project.ai.model.ChatMessage;

import java.util.List;

public interface AiProvider {

    String generateResponse(
            String systemPrompt,
            List<ChatMessage> conversationHistory
    );
}