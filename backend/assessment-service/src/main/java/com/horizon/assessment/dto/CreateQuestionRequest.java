package com.horizon.assessment.dto;

import com.horizon.assessment.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuestionRequest {
    @NotNull
    private Question.Type type;

    @NotBlank
    @Size(max = 10000)
    private String text;

    private String codeTemplate;

    @Size(max = 50)
    private String language;

    private List<CreateOptionRequest> options;

    private String correctAnswer;

    @Size(max = 5000)
    private String explanation;

    @Positive
    private Integer points = 10;

    private Integer orderIndex;

    @Size(max = 10)
    private String difficulty = "MEDIUM";

    private String metadata;
}