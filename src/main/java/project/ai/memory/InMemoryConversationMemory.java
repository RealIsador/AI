package project.ai.memory;

import org.springframework.stereotype.Component;
import project.ai.config.CompanionProperties;
import project.ai.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class InMemoryConversationMemory implements ConversationMemory {

    private final ConcurrentMap<String, List<ChatMessage>> conversations =
            new ConcurrentHashMap<>();

    private final CompanionProperties properties;

    public InMemoryConversationMemory(CompanionProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<ChatMessage> getMessages(String sessionId) {
        List<ChatMessage> messages = conversations.get(sessionId);

        if (messages == null) {
            return List.of();
        }

        synchronized (messages) {
            return List.copyOf(messages);
        }
    }

    @Override
    public void addMessage(String sessionId, ChatMessage message) {
        List<ChatMessage> messages = conversations.computeIfAbsent(
                sessionId,
                ignored -> new ArrayList<>()
        );

        synchronized (messages) {
            messages.add(message);
            trimHistory(messages);
        }
    }

    @Override
    public boolean clear(String sessionId) {
        return conversations.remove(sessionId) != null;
    }

    private void trimHistory(List<ChatMessage> messages) {
        int maximumMessages = properties.getMaximumHistoryMessages();

        if (maximumMessages < 1) {
            messages.clear();
            return;
        }

        while (messages.size() > maximumMessages) {
            messages.remove(0);
        }
    }
}