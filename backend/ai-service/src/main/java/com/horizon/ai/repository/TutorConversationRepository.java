package com.horizon.ai.repository;

import com.horizon.ai.entity.TutorConversation;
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
public interface TutorConversationRepository extends JpaRepository<TutorConversation, UUID> {

    List<TutorConversation> findByUserIdOrderByUpdatedAtDesc(UUID userId);

    Page<TutorConversation> findByUserId(UUID userId, Pageable pageable);

    List<TutorConversation> findByCourseId(UUID courseId);

    Optional<TutorConversation> findByUserIdAndCourseId(UUID userId, UUID courseId);
}