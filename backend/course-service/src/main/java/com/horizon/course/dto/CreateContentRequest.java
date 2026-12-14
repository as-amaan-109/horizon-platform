package com.horizon.course.dto;

import com.horizon.course.entity.ChapterContent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateContentRequest {
    @NotNull
    private ChapterContent.ContentType type;

    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 50000)
    private String content;

    private Integer orderIndex;

    @PositiveOrZero
    private Integer duration = 0;

    private String videoUrl;

    private Integer videoDuration;

    private String metadata;
}