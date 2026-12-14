package com.horizon.assessment.controller;

import com.horizon.assessment.dto.*;
import com.horizon.assessment.service.AssessmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    // ==================== Assessment CRUD ====================

    @PostMapping
    public ResponseEntity<AssessmentResponse> createAssessment(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAssessmentRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(assessmentService.createAssessment(instructorId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssessmentResponse> getAssessment(@PathVariable UUID id) {
        return ResponseEntity.ok(assessmentService.getAssessment(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssessmentResponse> updateAssessment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssessmentRequest request) {
        return ResponseEntity.ok(assessmentService.updateAssessment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssessment(@PathVariable UUID id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<AssessmentResponse>> getAssessmentsByCourse(@PathVariable UUID courseId) {
        return ResponseEntity.ok(assessmentService.getAssessmentsByCourse(courseId));
    }

    // ==================== Question Management ====================

    @PostMapping("/{assessmentId}/questions")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable UUID assessmentId,
            @Valid @RequestBody CreateQuestionRequest request) {
        return ResponseEntity.ok(assessmentService.addQuestion(assessmentId, request));
    }

    // ==================== Attempt Management ====================

    @PostMapping("/{assessmentId}/attempts")
    public ResponseEntity<AttemptResponse> startAttempt(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID assessmentId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(assessmentService.startAttempt(userId, assessmentId));
    }

    @PostMapping("/attempts/{attemptId}/submit")
    public ResponseEntity<AttemptResponse> submitAttempt(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID attemptId,
            @Valid @RequestBody SubmitAttemptRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(assessmentService.submitAttempt(userId, attemptId, request));
    }

    @GetMapping("/{assessmentId}/attempts/my")
    public ResponseEntity<List<AttemptResponse>> getMyAttempts(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID assessmentId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(assessmentService.getUserAttempts(userId, assessmentId));
    }

    @GetMapping("/attempts/history")
    public ResponseEntity<com.horizon.shared.dto.PageResponse<AttemptResponse>> getAttemptHistory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(assessmentService.getAttemptHistory(userId, page, size));
    }
}