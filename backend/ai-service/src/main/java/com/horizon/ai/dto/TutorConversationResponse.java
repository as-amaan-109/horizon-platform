package com.horizon.ai.dto;

import com.horizon.ai.entity.TutorConversation;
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
public class TutorConversationResponse {
    private UUID id;
    private UUID courseId;
    private UUID chapterId;
    private String title;
    private List<TutorConversation.TutorMessage> messages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}