package com.horizon.ai.controller;

import com.horizon.ai.dto.*;
import com.horizon.ai.service.AiGenerationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiGenerationService aiGenerationService;

    // ==================== Course Generation ====================

    @PostMapping("/generate/course")
    public ResponseEntity<AiGenerationResponse> generateCourse(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GenerateCourseRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.generateCourse(userId, request));
    }

    // ==================== Chapter Content Generation ====================

    @PostMapping("/generate/chapter-content")
    public ResponseEntity<AiGenerationResponse> generateChapterContent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GenerateChapterContentRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.generateChapterContent(userId, request));
    }

    // ==================== Career Path Generation ====================

    @PostMapping("/generate/career-path")
    public ResponseEntity<CareerPathResponse> generateCareerPath(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GenerateCareerPathRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.generateCareerPath(userId, request));
    }

    // ==================== Assessment Generation ====================

    @PostMapping("/generate/assessment")
    public ResponseEntity<AiGenerationResponse> generateAssessment(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GenerateAssessmentRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.generateAssessmentQuestions(userId, request));
    }

    // ==================== AI Tutor ====================

    @PostMapping("/tutor/ask")
    public ResponseEntity<TutorResponse> askTutor(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TutorRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.askTutor(userId, request));
    }

    @GetMapping("/tutor/conversations")
    public ResponseEntity<List<TutorConversationResponse>> getConversations(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.getUserConversations(userId));
    }

    @GetMapping("/tutor/conversations/{conversationId}")
    public ResponseEntity<TutorConversationResponse> getConversation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID conversationId) {
        return ResponseEntity.ok(aiGenerationService.getConversation(conversationId));
    }

    // ==================== History ====================

    @GetMapping("/history")
    public ResponseEntity<List<AiGenerationResponse>> getHistory(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(aiGenerationService.getGenerationHistory(userId));
    }
}