package com.ai.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class JobCard {
    private String job_title;
    private List<String> skills_required;
    private String avg_salary;
    private String description;
}
