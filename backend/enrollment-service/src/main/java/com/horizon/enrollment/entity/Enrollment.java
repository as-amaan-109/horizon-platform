package com.horizon.enrollment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "enrollments", indexes = {
    @Index(name = "idx_enrollment_user", columnList = "user_id"),
    @Index(name = "idx_enrollment_course", columnList = "course_id"),
    @Index(name = "idx_enrollment_user_course", columnList = "user_id, course_id", unique = true),
    @Index(name = "idx_enrollment_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "course_id", nullable = false)
    private UUID courseId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @Column(name = "progress_percentage", nullable = false)
    private Double progressPercentage = 0.0;

    @ElementCollection
    @CollectionTable(name = "enrollment_completed_chapters", joinColumns = @JoinColumn(name = "enrollment_id"))
    @Column(name = "chapter_id")
    private List<UUID> completedChapterIds = new ArrayList<>();

    @Column(name = "current_chapter_id")
    private UUID currentChapterId;

    @Column(name = "certificate_id")
    private UUID certificateId;

    @Column(name = "enrolled_at", nullable = false)
    private LocalDateTime enrolledAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    public enum Status {
        ACTIVE, COMPLETED, DROPPED, EXPIRED
    }
}