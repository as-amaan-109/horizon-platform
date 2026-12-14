package com.horizon.ai.repository;

import com.horizon.ai.entity.AiGeneration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AiGenerationRepository extends JpaRepository<AiGeneration, UUID> {

    List<AiGeneration> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Page<AiGeneration> findByUserId(UUID userId, Pageable pageable);

    List<AiGeneration> findByCourseId(UUID courseId);

    List<AiGeneration> findByChapterId(UUID chapterId);

    @Query("SELECT ag FROM AiGeneration ag WHERE ag.userId = :userId AND ag.generationType = :type ORDER BY ag.createdAt DESC")
    List<AiGeneration> findByUserIdAndGenerationType(@Param("userId") UUID userId, @Param("type") AiGeneration.GenerationType type);
}