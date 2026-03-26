package com.ai.copilot.repository.airepository;

import com.ai.copilot.entity.aientity.ConversationUserMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationUserMapRepository extends JpaRepository<ConversationUserMap, Long> {
    Optional<ConversationUserMap> findByUserId(Long userId);
}
