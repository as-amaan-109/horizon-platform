package com.horizon.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_generations", indexes = {
    @Index(name = "idx_ai_generation_user", columnList = "user_id"),
    @Index(name = "idx_ai_generation_type", columnList = "generation_type"),
    @Index(name = "idx_ai_generation_status", columnList = "status"),
    @Index(name = "idx_ai_generation_course", columnList = "course_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiGeneration {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "generation_type", nullable = false, length = 30)
    private GenerationType generationType;

    @Column(columnDefinition = "TEXT")
    private String prompt;

    @Column(columnDefinition = "TEXT")
    private String context;

    @Column(name = "model_used", length = 100)
    private String modelUsed;

    @Column(columnDefinition = "TEXT")
    private String result;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    @Column(name = "completion_tokens")
    private Integer completionTokens;

    @Column(name = "total_tokens")
    private Integer totalTokens;

    @Column(name = "course_id")
    private UUID courseId;

    @Column(name = "chapter_id")
    private UUID chapterId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    public enum GenerationType {
        COURSE_GENERATION,
        CHAPTER_CONTENT,
        CAREER_PATH,
        ASSESSMENT_QUESTIONS,
        CONTENT_IMPROVEMENT,
        SUMMARY_GENERATION,
        TUTOR_RESPONSE
    }

    public enum Status {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}