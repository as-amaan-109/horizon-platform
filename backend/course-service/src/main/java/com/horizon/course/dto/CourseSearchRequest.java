package com.horizon.course.dto;

import com.horizon.course.entity.Course;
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
public class CourseSearchRequest {
    private String query;
    private String category;
    private Course.Level level;
    private UUID instructorId;
    private List<String> tags;
    private Double minPrice;
    private Double maxPrice;
    private Integer minRating;
    private String sortBy = "publishedAt";
    private String sortDir = "desc";
    private int page = 0;
    private int size = 20;
}