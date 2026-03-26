package com.ai.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class OptionDto {
    private Long assessmentId;
    private Long questionId;
    private List<String> response;
}
