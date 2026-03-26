package com.ai.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class AssessmentDto {
    private Long assessmentId;
    private Long questionId;
}
