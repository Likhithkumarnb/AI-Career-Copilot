package com.ai.copilot.repository.assessment;

import com.ai.copilot.entity.User;
import com.ai.copilot.entity.personality.Assessment;
import com.ai.copilot.entity.personality.OptionEntity;
import com.ai.copilot.entity.personality.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OptionRepo extends JpaRepository<OptionEntity,Long> {

    List<OptionEntity> findByAssessmentIdAndUser(long l, User user);

    Optional<OptionEntity> findByUserAndQuestionAndAssessment(User user, Question question, Assessment assessment);
}
