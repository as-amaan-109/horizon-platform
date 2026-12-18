package com.horizon.assessment.repository;

import com.horizon.assessment.entity.Attempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttemptRepository extends JpaRepository<Attempt, UUID> {

    List<Attempt> findByAssessmentIdAndUserId(UUID assessmentId, UUID userId);

    Page<Attempt> findByAssessmentIdAndUserId(UUID assessmentId, UUID userId, Pageable pageable);

    Page<Attempt> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<Attempt> findByAssessmentIdAndUserIdAndStatusIn(UUID assessmentId, UUID userId, List<Attempt.Status> statuses);

    @Query("SELECT COUNT(a) FROM Attempt a WHERE a.assessmentId = :assessmentId AND a.userId = :userId AND a.status IN :statuses")
    long countAttemptsByUserAndStatuses(@Param("assessmentId") UUID assessmentId, @Param("userId") UUID userId, @Param("statuses") List<Attempt.Status> statuses);
}