package com.horizon.course.dto;

import com.horizon.course.entity.Course;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateCourseRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 10000)
    private String description;

    private String thumbnailUrl;

    @Size(max = 100)
    private String category;

    @NotNull
    private Course.Level level = Course.Level.BEGINNER;

    @PositiveOrZero
    private Double price = 0.0;

    @Size(min = 3, max = 3)
    private String currency = "USD";

    private List<String> tags;

    @Size(min = 2, max = 10)
    private String language = "en";

    private List<String> requirements;

    private List<String> learningOutcomes;
}