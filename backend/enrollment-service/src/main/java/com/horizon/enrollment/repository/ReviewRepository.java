package com.horizon.enrollment.repository;

import com.horizon.enrollment.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Optional<Review> findByUserIdAndCourseId(UUID userId, UUID courseId);

    List<Review> findByCourseIdOrderByCreatedAtDesc(UUID courseId);

    Page<Review> findByCourseId(UUID courseId, Pageable pageable);

    Double getAverageRatingByCourseId(UUID courseId);

    Long countByCourseId(UUID courseId);
}