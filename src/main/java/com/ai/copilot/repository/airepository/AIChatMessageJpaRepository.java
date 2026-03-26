package com.ai.copilot.repository.airepository;

import com.ai.copilot.entity.aichat.AIChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIChatMessageJpaRepository extends JpaRepository<AIChatEntity,Long> {

    List<AIChatEntity> findByConversationIdOrderByTimestampAsc(String conversationId);

    void deleteByConversationId(String conversationId);
}
