package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Assessment;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAssessmentRequest {
    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    private Assessment.Type type;

    @PositiveOrZero
    private Integer passingScore;

    private Integer timeLimitMinutes;

    @Positive
    private Integer maxAttempts;

    private Boolean shuffleQuestions;

    private Boolean showCorrectAnswers;
}