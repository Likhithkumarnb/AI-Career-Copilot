package com.ai.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CareerProfileDTO {
    private String currentRole;
    private int yearsOfExperience;
    private String targetRole;
    private String targetIndustry;
    private List<String> skills;
}
