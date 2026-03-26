package com.ai.copilot.repository.assessment;

import com.ai.copilot.entity.personality.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentRepo extends JpaRepository<Assessment , Long> {
}
