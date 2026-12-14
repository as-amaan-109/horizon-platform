package com.horizon.course.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "forks", indexes = {
    @Index(name = "idx_fork_original", columnList = "original_course_id"),
    @Index(name = "idx_fork_user", columnList = "user_id"),
    @Index(name = "idx_fork_status", columnList = "status"),
    @Index(name = "idx_fork_forked_course", columnList = "forked_course_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fork {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "original_course_id", nullable = false)
    private UUID originalCourseId;

    @Column(name = "forked_course_id", nullable = false, unique = true)
    private UUID forkedCourseId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @Column(name = "changes_summary", columnDefinition = "TEXT")
    private String changesSummary;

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
        ACTIVE, MERGED, ABANDONED
    }
}