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
public class GenerateCourseRequest {
    @NotBlank
    @Size(max = 200)
    private String topic;

    @NotNull
    private CourseLevel level = CourseLevel.BEGINNER;

    @Positive
    private Integer duration = 10;

    @Size(max = 500)
    private String targetAudience;

    private List<String> prerequisites;

    private UUID courseId;

    public enum CourseLevel {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    public String getPrompt() {
        return String.format("Generate a %s level course on %s for %s", level, topic, targetAudience);
    }
}