package com.ai.copilot.repository.airepository;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public class LimitedContextChatMemory implements ChatMemory {

    private final ChatMemoryRepository repository; // This will be your JdbcChatMemoryRepository
    private final int windowSize;

    // Constructor: Takes the repository and window size
    public LimitedContextChatMemory(ChatMemoryRepository repository, int windowSize) {
        this.repository = repository;
        this.windowSize = windowSize;
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        repository.saveAll(conversationId, messages);
    }

    @Override
    public List<Message> get(String conversationId) {
        List<Message> fullHistoryFromDb = repository.findByConversationId(conversationId);
        int fromIndex = Math.max(0, fullHistoryFromDb.size() - windowSize);
        return fullHistoryFromDb.subList(fromIndex, fullHistoryFromDb.size());
    }

    @Override
    public void clear(String conversationId) {
        repository.deleteByConversationId(conversationId);
    }
}
