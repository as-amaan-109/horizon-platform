package com.horizon.course.dto;

import com.horizon.course.entity.Course;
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
public class CourseResponse {
    private UUID id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String category;
    private Course.Level level;
    private Course.Status status;
    private Double price;
    private String currency;
    private UUID instructorId;
    private List<String> tags;
    private Integer enrollmentCount;
    private Double rating;
    private Integer reviewCount;
    private Integer estimatedHours;
    private String language;
    private List<String> requirements;
    private List<String> learningOutcomes;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ChapterResponse> chapters;
}