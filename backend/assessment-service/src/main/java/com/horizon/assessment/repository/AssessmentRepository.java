package com.horizon.assessment.repository;

import com.horizon.assessment.entity.Assessment;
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
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    List<Assessment> findByCourseId(UUID courseId);

    List<Assessment> findByChapterId(UUID chapterId);

    @Query("""
        SELECT a FROM Assessment a
        LEFT JOIN FETCH a.questions q
        LEFT JOIN FETCH q.options
        WHERE a.courseId = :courseId
        ORDER BY a.createdAt DESC
        """)
    List<Assessment> findByCourseIdWithQuestions(@Param("courseId") UUID courseId);

    Optional<Assessment> findByIdWithQuestions(UUID id);

    @Query("""
        SELECT a FROM Assessment a
        LEFT JOIN FETCH a.questions q
        LEFT JOIN FETCH q.options
        WHERE a.id = :id
        """)
    Optional<Assessment> findByIdWithFullContent(UUID id);
}