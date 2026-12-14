package com.horizon.enrollment.controller;

import com.horizon.enrollment.dto.*;
import com.horizon.enrollment.service.EnrollmentService;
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
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    // ==================== Enrollment ====================

    @PostMapping("/{courseId}")
    public ResponseEntity<EnrollmentResponse> enroll(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.enroll(userId, courseId));
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<EnrollmentResponse> getEnrollment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.getEnrollment(userId, courseId));
    }

    @GetMapping("/my")
    public ResponseEntity<com.horizon.shared.dto.PageResponse<EnrollmentResponse>> getMyEnrollments(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.getUserEnrollments(userId, page, size));
    }

    @GetMapping("/my/active")
    public ResponseEntity<List<EnrollmentResponse>> getActiveEnrollments(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.getActiveEnrollments(userId));
    }

    @PatchMapping("/{courseId}/progress")
    public ResponseEntity<EnrollmentResponse> updateProgress(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @Valid @RequestBody UpdateProgressRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.updateProgress(userId, courseId, request));
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> dropCourse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        enrollmentService.dropCourse(userId, courseId);
        return ResponseEntity.ok().build();
    }

    // ==================== Certificate ====================

    @PostMapping("/{courseId}/certificate")
    public ResponseEntity<CertificateResponse> generateCertificate(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.generateCertificate(userId, courseId));
    }

    @GetMapping("/certificates/{certificateId}")
    public ResponseEntity<CertificateResponse> getCertificate(
            @PathVariable UUID certificateId) {
        return ResponseEntity.ok(enrollmentService.getCertificate(certificateId));
    }

    @GetMapping("/certificates/verify/{certificateNumber}")
    public ResponseEntity<CertificateResponse> verifyCertificate(
            @PathVariable String certificateNumber) {
        return ResponseEntity.ok(enrollmentService.verifyCertificate(certificateNumber));
    }

    // ==================== Reviews ====================

    @PostMapping("/{courseId}/reviews")
    public ResponseEntity<ReviewResponse> createReview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @Valid @RequestBody CreateReviewRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(enrollmentService.createReview(userId, courseId, request));
    }

    @GetMapping("/{courseId}/reviews")
    public ResponseEntity<com.horizon.shared.dto.PageResponse<ReviewResponse>> getReviews(
            @PathVariable UUID courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(enrollmentService.getCourseReviews(courseId, page, size));
    }

    @GetMapping("/{courseId}/reviews/summary")
    public ResponseEntity<ReviewSummary> getReviewSummary(@PathVariable UUID courseId) {
        return ResponseEntity.ok(enrollmentService.getCourseReviewSummary(courseId));
    }
}