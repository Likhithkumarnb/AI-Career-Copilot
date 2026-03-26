package com.ai.copilot.repository;

import com.ai.copilot.entity.resume.ResumeUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeRepository extends JpaRepository<ResumeUpload , Long> {
}
