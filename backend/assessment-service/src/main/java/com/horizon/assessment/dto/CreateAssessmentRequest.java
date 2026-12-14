package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Assessment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssessmentRequest {
    @NotNull
    private UUID courseId;

    private UUID chapterId;

    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    @NotNull
    private Assessment.Type type = Assessment.Type.QUIZ;

    @PositiveOrZero
    private Integer passingScore = 70;

    private Integer timeLimitMinutes;

    @Positive
    private Integer maxAttempts = 3;

    private Boolean shuffleQuestions = false;

    private Boolean showCorrectAnswers = true;
}