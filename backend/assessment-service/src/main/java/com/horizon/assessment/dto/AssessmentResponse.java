package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Assessment;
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
public class AssessmentResponse {
    private UUID id;
    private UUID courseId;
    private UUID chapterId;
    private String title;
    private String description;
    private Assessment.Type type;
    private List<QuestionResponse> questions;
    private Integer passingScore;
    private Integer timeLimitMinutes;
    private Integer maxAttempts;
    private Boolean shuffleQuestions;
    private Boolean showCorrectAnswers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}