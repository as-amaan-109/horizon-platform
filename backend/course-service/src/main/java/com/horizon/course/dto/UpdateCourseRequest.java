package com.horizon.course.dto;

import com.horizon.course.entity.Course;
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
public class UpdateCourseRequest {
    @Size(max = 200)
    private String title;

    @Size(max = 10000)
    private String description;

    private String thumbnailUrl;

    @Size(max = 100)
    private String category;

    private Course.Level level;

    @PositiveOrZero
    private Double price;

    @Size(min = 3, max = 3)
    private String currency;

    private List<String> tags;

    @Size(min = 2, max = 10)
    private String language;

    private List<String> requirements;

    private List<String> learningOutcomes;
}