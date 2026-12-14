package com.horizon.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "career_paths", indexes = {
    @Index(name = "idx_career_path_user", columnList = "user_id"),
    @Index(name = "idx_career_path_demand", columnList = "demand_level")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerPath {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(name = "career_path_skills", joinColumns = @JoinColumn(name = "career_path_id"))
    @Column(name = "skill", length = 100)
    private List<String> skills;

    @ElementCollection
    @CollectionTable(name = "career_path_courses", joinColumns = @JoinColumn(name = "career_path_id"))
    @Column(name = "course_id")
    private List<UUID> courseIds;

    @Column(name = "estimated_months")
    private Integer estimatedMonths;

    @Embedded
    private SalaryRange salaryRange;

    @Enumerated(EnumType.STRING)
    @Column(name = "demand_level", length = 10)
    private DemandLevel demandLevel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class SalaryRange {
        private Double min;
        private Double max;
        private String currency = "USD";
    }

    public enum DemandLevel {
        HIGH, MEDIUM, LOW
    }
}