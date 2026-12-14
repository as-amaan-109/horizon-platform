package com.horizon.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionResponse {
    private UUID id;
    private UUID questionId;
    private String text;
    private Boolean isCorrect;
    private Integer orderIndex;
    private String explanation;
    private LocalDateTime createdAt;
}