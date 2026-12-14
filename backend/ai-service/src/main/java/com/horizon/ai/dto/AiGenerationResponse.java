package com.horizon.ai.dto;

import com.horizon.ai.entity.AiGeneration;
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
public class AiGenerationResponse {
    private UUID id;
    private AiGeneration.GenerationType generationType;
    private String prompt;
    private String result;
    private AiGeneration.Status status;
    private String modelUsed;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    private String errorMessage;
    private UUID courseId;
    private UUID chapterId;
    private LocalDateTime createdAt;
}