package com.horizon.course.repository;

import com.horizon.course.entity.Chapter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, UUID> {

    List<Chapter> findByCourseIdOrderByOrderIndexAsc(UUID courseId);

    @Query("""
        SELECT c FROM Chapter c
        LEFT JOIN FETCH c.contents
        WHERE c.course.id = :courseId
        ORDER BY c.orderIndex ASC
        """)
    List<Chapter> findByCourseIdWithContents(@Param("courseId") UUID courseId);

    Optional<Chapter> findByIdWithContents(UUID id);

    long countByCourseId(UUID courseId);

    @Modifying
    @Query("UPDATE Chapter c SET c.orderIndex = c.orderIndex + 1 WHERE c.course.id = :courseId AND c.orderIndex >= :orderIndex")
    void shiftOrderIndexAfter(@Param("courseId") UUID courseId, @Param("orderIndex") Integer orderIndex);

    @Modifying
    @Query("UPDATE Chapter c SET c.orderIndex = c.orderIndex - 1 WHERE c.course.id = :courseId AND c.orderIndex > :orderIndex")
    void shiftOrderIndexBefore(@Param("courseId") UUID courseId, @Param("orderIndex") Integer orderIndex);
}