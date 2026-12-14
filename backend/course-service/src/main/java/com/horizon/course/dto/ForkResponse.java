package com.horizon.course.dto;

import com.horizon.course.entity.Fork;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForkResponse {
    private UUID id;
    private UUID originalCourseId;
    private UUID forkedCourseId;
    private UUID userId;
    private String title;
    private String description;
    private Fork.Status status;
    private String changesSummary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}