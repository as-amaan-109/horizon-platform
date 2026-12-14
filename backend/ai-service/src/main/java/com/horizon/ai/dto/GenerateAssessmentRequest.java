package com.horizon.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateAssessmentRequest {
    @NotBlank
    @Size(max = 200)
    private String courseTitle;

    @NotBlank
    @Size(max = 200)
    private String chapterTitle;

    @Size(max = 10000)
    private String contentSummary;

    @Positive
    private Integer questionCount = 10;

    @NotNull
    private Difficulty difficulty = Difficulty.MEDIUM;

    @NotNull
    private List<QuestionType> questionTypes;

    private UUID courseId;

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    public enum QuestionType {
        SINGLE_CHOICE, MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, CODE
    }

    public String getPrompt() {
        return String.format("Generate %d %s questions for %s", questionCount, difficulty, chapterTitle);
    }
}