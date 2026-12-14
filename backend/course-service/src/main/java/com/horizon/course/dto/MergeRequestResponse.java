package com.horizon.course.dto;

import com.horizon.course.entity.MergeRequest;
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
public class MergeRequestResponse {
    private UUID id;
    private UUID forkId;
    private String title;
    private String description;
    private MergeRequest.Status status;
    private UUID reviewerId;
    private LocalDateTime reviewedAt;
    private String reviewNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}