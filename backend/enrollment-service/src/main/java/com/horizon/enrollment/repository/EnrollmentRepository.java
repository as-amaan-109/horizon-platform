package com.horizon.enrollment.repository;

import com.horizon.enrollment.entity.Enrollment;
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
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    Optional<Enrollment> findByUserIdAndCourseId(UUID userId, UUID courseId);

    List<Enrollment> findByUserIdOrderByEnrolledAtDesc(UUID userId);

    Page<Enrollment> findByUserId(UUID userId, Pageable pageable);

    List<Enrollment> findByCourseId(UUID courseId);

    long countByCourseId(UUID courseId);

    long countByUserIdAndStatus(UUID userId, Enrollment.Status status);

    @Query("SELECT e FROM Enrollment e WHERE e.userId = :userId AND e.status = :status ORDER BY e.lastAccessedAt DESC")
    List<Enrollment> findActiveEnrollmentsByUser(@Param("userId") UUID userId, @Param("status") Enrollment.Status status);
}