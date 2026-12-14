package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Question;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse {
    private UUID id;
    private UUID assessmentId;
    private Question.Type type;
    private String text;
    private String codeTemplate;
    private String language;
    private List<OptionResponse> options;
    private String correctAnswer;
    private String explanation;
    private Integer points;
    private Integer orderIndex;
    private String difficulty;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}