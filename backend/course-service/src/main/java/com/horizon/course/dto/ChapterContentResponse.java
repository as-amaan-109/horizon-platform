package com.horizon.course.dto;

import com.horizon.course.entity.ChapterContent;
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
public class ChapterContentResponse {
    private UUID id;
    private UUID chapterId;
    private ChapterContent.ContentType type;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer duration;
    private String videoUrl;
    private Integer videoDuration;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}