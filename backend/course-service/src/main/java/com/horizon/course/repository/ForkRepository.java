package com.horizon.course.repository;

import com.horizon.course.entity.Fork;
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
public interface ForkRepository extends JpaRepository<Fork, UUID> {

    List<Fork> findByUserId(UUID userId);

    List<Fork> findByOriginalCourseId(UUID originalCourseId);

    Optional<Fork> findByForkedCourseId(UUID forkedCourseId);

    Page<Fork> findByUserId(UUID userId, Pageable pageable);

    Page<Fork> findByOriginalCourseId(UUID originalCourseId, Pageable pageable);

    boolean existsByUserIdAndOriginalCourseId(UUID userId, UUID originalCourseId);

    long countByOriginalCourseId(UUID originalCourseId);
}