package com.ai.copilot.repository.airepository;

import com.ai.copilot.entity.aichat.AIChatEntity;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomAIJpaChatMemoryRepository implements ChatMemoryRepository {

    private final AIChatMessageJpaRepository jpaRepository;


    public CustomAIJpaChatMemoryRepository(AIChatMessageJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }


    @Override
    public List<String> findConversationIds() {
        return List.of();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        List<AIChatEntity> entities = jpaRepository.findByConversationIdOrderByTimestampAsc(conversationId);

        return entities.stream()
                .map(entity -> {
                    MessageType type = MessageType.valueOf(entity.getMessageType());
                    Message msg;

                    // No messageProperties map needed
                    switch (type) {
                        case USER:
                            msg = new UserMessage(entity.getContent()); // No properties passed
                            break;
                        case ASSISTANT:
                            msg = new AssistantMessage(entity.getContent()); // No properties passed
                            break;
                        case SYSTEM:
                            msg = new SystemMessage(entity.getContent()); // No properties passed
                            break;
                        case TOOL:
                            ToolResponseMessage.ToolResponse toolResponse = new ToolResponseMessage.ToolResponse(
                                    "unknown_tool_id", // Placeholder if not stored
                                    "unknown_tool_name", // Placeholder if not stored
                                    entity.getContent() // The actual tool output
                            );
                            List<ToolResponseMessage.ToolResponse> toolResponses = List.of(toolResponse); // Wrap in a list
                            msg = new ToolResponseMessage(toolResponses);
                            break;
                        default:
                            System.err.println("Warning: Encountered unhandled MessageType: " + type + ". Defaulting to SystemMessage.");
                            msg = new SystemMessage(entity.getContent()); // Default with no properties
                            break;
                    }
                    return msg;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        List<AIChatEntity> existingMessages = jpaRepository.findByConversationIdOrderByTimestampAsc(conversationId);
        List<String> existingContents = existingMessages.stream()
                .map(AIChatEntity::getContent)
                .collect(Collectors.toList());

        List<AIChatEntity> entitiesToSave = messages.stream()
                .filter(message -> !existingContents.contains(message.getText()))
                .map(message -> {
                    AIChatEntity entity = new AIChatEntity();
                    entity.setConversationId(conversationId);
                    entity.setMessageType(message.getMessageType().name());
                    entity.setContent(message.getText());
                    entity.setTimestamp(LocalDateTime.now()); // Set current timestamp

                    return entity;
                })
                .collect(Collectors.toList());

        jpaRepository.saveAll(entitiesToSave);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        jpaRepository.deleteByConversationId(conversationId);
    }
}
