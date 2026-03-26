package com.ai.copilot.repository;

import com.ai.copilot.dto.GeneratedResponseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneratedResponseRepo extends JpaRepository<GeneratedResponseEntity, Long> {
}
