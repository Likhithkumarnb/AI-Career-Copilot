package com.ai.copilot.repository.assessment;

import com.ai.copilot.entity.personality.Assessment;
import com.ai.copilot.entity.personality.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepo extends JpaRepository<Question,Long> {
    List<Question> findByAssessment(Assessment assessment);
}
