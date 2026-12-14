package com.horizon.assessment.repository;

import com.horizon.assessment.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {

    List<Question> findByAssessmentIdOrderByOrderIndexAsc(UUID assessmentId);

    List<Question> findByAssessmentIdWithOptions(UUID assessmentId);
}