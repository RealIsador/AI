package project.ai.memory;

import project.ai.model.ChatMessage;

import java.util.List;

public interface ConversationMemory {

    List<ChatMessage> getMessages(String sessionId);

    void addMessage(String sessionId, ChatMessage message);

    boolean clear(String sessionId);
}