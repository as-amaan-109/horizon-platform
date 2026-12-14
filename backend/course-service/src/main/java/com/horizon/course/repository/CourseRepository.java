package com.horizon.course.repository;

import com.horizon.course.entity.Course;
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
public interface CourseRepository extends JpaRepository<Course, UUID> {

    List<Course> findByInstructorId(UUID instructorId);

    List<Course> findByStatus(Course.Status status);

    Page<Course> findByStatus(Course.Status status, Pageable pageable);

    Page<Course> findByInstructorId(UUID instructorId, Pageable pageable);

    @Query("""
        SELECT c FROM Course c
        WHERE c.status = :status
        AND (:category IS NULL OR c.category = :category)
        AND (:level IS NULL OR c.level = :level)
        AND (:query IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:instructorId IS NULL OR c.instructorId = :instructorId)
        ORDER BY c.publishedAt DESC
        """)
    Page<Course> searchPublished(
            @Param("status") Course.Status status,
            @Param("category") String category,
            @Param("level") Course.Level level,
            @Param("query") String query,
            @Param("instructorId") UUID instructorId,
            Pageable pageable);

    @Query("SELECT c FROM Course c WHERE c.id IN :ids")
    List<Course> findByIds(List<UUID> ids);

    Optional<Course> findByIdWithChapters(UUID id);

    @Query("""
        SELECT c FROM Course c
        LEFT JOIN FETCH c.chapters ch
        LEFT JOIN FETCH ch.contents
        WHERE c.id = :id
        """)
    Optional<Course> findByIdWithFullContent(UUID id);

    long countByInstructorId(UUID instructorId);

    long countByStatus(Course.Status status);
}