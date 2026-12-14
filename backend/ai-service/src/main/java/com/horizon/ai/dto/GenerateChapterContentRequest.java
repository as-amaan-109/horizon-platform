package com.horizon.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class GenerateChapterContentRequest {
    @NotBlank
    @Size(max = 200)
    private String courseTitle;

    @NotBlank
    @Size(max = 200)
    private String chapterTitle;

    @Size(max = 5000)
    private String chapterDescription;

    private List<String> learningObjectives;

    @NotNull
    private ContentType contentType = ContentType.TEXT;

    @Size(max = 50000)
    private String previousContent;

    private UUID courseId;
    private UUID chapterId;

    public enum ContentType {
        VIDEO, TEXT, QUIZ, ASSIGNMENT, CODE, PDF, EMBED
    }

    public String getPrompt() {
        return String.format("Generate %s content for chapter '%s' in course '%s'", contentType, chapterTitle, courseTitle);
    }
}