package project.ai.service;

import org.springframework.stereotype.Service;
import project.ai.config.CompanionProperties;
import project.ai.dto.ConversationRequest;
import project.ai.dto.ConversationResetResponse;
import project.ai.dto.ConversationResponse;
import project.ai.memory.ConversationMemory;
import project.ai.model.ChatMessage;
import project.ai.provider.AiProvider;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationMemory conversationMemory;
    private final AiProvider aiProvider;
    private final CompanionPromptFactory promptFactory;
    private final CompanionProperties properties;

    public ConversationService(
            ConversationMemory conversationMemory,
            AiProvider aiProvider,
            CompanionPromptFactory promptFactory,
            CompanionProperties properties
    ) {
        this.conversationMemory = conversationMemory;
        this.aiProvider = aiProvider;
        this.promptFactory = promptFactory;
        this.properties = properties;
    }

    public ConversationResponse converse(ConversationRequest request) {
        String sessionId = request.sessionId().trim();
        String userMessage = request.message().trim();

        List<ChatMessage> conversation =
                new ArrayList<>(conversationMemory.getMessages(sessionId));

        ChatMessage newUserMessage = ChatMessage.user(userMessage);
        conversation.add(newUserMessage);

        String assistantResponse = aiProvider.generateResponse(
                promptFactory.createSystemPrompt(),
                conversation
        );

        conversationMemory.addMessage(sessionId, newUserMessage);
        conversationMemory.addMessage(
                sessionId,
                ChatMessage.assistant(assistantResponse)
        );

        return new ConversationResponse(
                sessionId,
                properties.getName(),
                assistantResponse,
                Instant.now()
        );
    }

    public ConversationResetResponse resetConversation(String sessionId) {
        String normalizedSessionId = sessionId.trim();
        boolean cleared = conversationMemory.clear(normalizedSessionId);

        return new ConversationResetResponse(
                normalizedSessionId,
                cleared,
                cleared
                        ? "Conversation memory cleared."
                        : "No conversation memory existed for this session."
        );
    }
}