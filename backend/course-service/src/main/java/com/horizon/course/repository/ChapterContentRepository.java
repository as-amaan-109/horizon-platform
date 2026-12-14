package com.horizon.course.repository;

import com.horizon.course.entity.ChapterContent;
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
public interface ChapterContentRepository extends JpaRepository<ChapterContent, UUID> {

    List<ChapterContent> findByChapterIdOrderByOrderIndexAsc(UUID chapterId);

    @Query("""
        SELECT c FROM ChapterContent c
        WHERE c.chapter.id = :chapterId
        ORDER BY c.orderIndex ASC
        """)
    List<ChapterContent> findByChapterId(@Param("chapterId") UUID chapterId);

    long countByChapterId(UUID chapterId);

    @Modifying
    @Query("UPDATE ChapterContent c SET c.orderIndex = c.orderIndex + 1 WHERE c.chapter.id = :chapterId AND c.orderIndex >= :orderIndex")
    void shiftOrderIndexAfter(@Param("chapterId") UUID chapterId, @Param("orderIndex") Integer orderIndex);
}