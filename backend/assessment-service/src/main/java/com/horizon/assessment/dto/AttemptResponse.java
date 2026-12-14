package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Attempt;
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
public class AttemptResponse {
    private UUID id;
    private UUID assessmentId;
    private UUID userId;
    private Integer score;
    private Boolean passed;
    private Attempt.Status status;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Integer timeSpentSeconds;
    private LocalDateTime createdAt;
}