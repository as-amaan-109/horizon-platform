package com.horizon.enrollment.service;

import com.horizon.enrollment.dto.*;
import com.horizon.enrollment.entity.*;
import com.horizon.enrollment.repository.*;
import com.horizon.shared.dto.PageResponse;
import com.horizon.shared.exception.HorizonException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CertificateRepository certificateRepository;
    private final ReviewRepository reviewRepository;

    // ==================== Enrollment ====================

    public EnrollmentResponse enroll(UUID userId, UUID courseId) {
        if (enrollmentRepository.findByUserIdAndCourseId(userId, courseId).isPresent()) {
            throw HorizonException.conflict("Already enrolled in this course");
        }

        Enrollment enrollment = Enrollment.builder()
                .userId(userId)
                .courseId(courseId)
                .status(Enrollment.Status.ACTIVE)
                .progressPercentage(0.0)
                .enrolledAt(LocalDateTime.now())
                .lastAccessedAt(LocalDateTime.now())
                .build();

        enrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(enrollment);
    }

    public EnrollmentResponse getEnrollment(UUID userId, UUID courseId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> HorizonException.notFound("Enrollment not found"));
        return mapToEnrollmentResponse(enrollment);
    }

    public PageResponse<EnrollmentResponse> getUserEnrollments(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Enrollment> enrollments = enrollmentRepository.findByUserId(userId, pageable);
        return PageResponse.of(enrollments.map(this::mapToEnrollmentResponse));
    }

    public List<EnrollmentResponse> getActiveEnrollments(UUID userId) {
        return enrollmentRepository.findActiveEnrollmentsByUser(userId, Enrollment.Status.ACTIVE)
                .stream()
                .map(this::mapToEnrollmentResponse)
                .collect(Collectors.toList());
    }

    public EnrollmentResponse updateProgress(UUID userId, UUID courseId, UpdateProgressRequest request) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> HorizonException.notFound("Enrollment not found"));

        if (request.getCompletedChapterId() != null) {
            if (!enrollment.getCompletedChapterIds().contains(request.getCompletedChapterId())) {
                enrollment.getCompletedChapterIds().add(request.getCompletedChapterId());
            }
        }

        if (request.getCurrentChapterId() != null) {
            enrollment.setCurrentChapterId(request.getCurrentChapterId());
        }

        if (request.getProgressPercentage() != null) {
            enrollment.setProgressPercentage(request.getProgressPercentage());
        }

        enrollment.setLastAccessedAt(LocalDateTime.now());

        // Check for completion
        if (enrollment.getProgressPercentage() >= 100 && enrollment.getStatus() == Enrollment.Status.ACTIVE) {
            enrollment.setStatus(Enrollment.Status.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
            // Certificate generation would be triggered here
        }

        enrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(enrollment);
    }

    public void dropCourse(UUID userId, UUID courseId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> HorizonException.notFound("Enrollment not found"));

        enrollment.setStatus(Enrollment.Status.DROPPED);
        enrollmentRepository.save(enrollment);
    }

    // ==================== Certificate ====================

    public CertificateResponse generateCertificate(UUID userId, UUID courseId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> HorizonException.notFound("Enrollment not found"));

        if (enrollment.getStatus() != Enrollment.Status.COMPLETED) {
            throw HorizonException.conflict("Course not completed yet");
        }

        if (certificateRepository.findByEnrollmentId(enrollment.getId()).isPresent()) {
            throw HorizonException.conflict("Certificate already exists");
        }

        String certificateNumber = generateCertificateNumber();

        Certificate certificate = Certificate.builder()
                .userId(userId)
                .courseId(courseId)
                .enrollmentId(enrollment.getId())
                .certificateNumber(certificateNumber)
                .issuedAt(LocalDateTime.now())
                .verificationHash(generateVerificationHash(certificateNumber))
                .build();

        certificate = certificateRepository.save(certificate);

        enrollment.setCertificateId(certificate.getId());
        enrollmentRepository.save(enrollment);

        // In production, generate PDF asynchronously
        // pdfGenerationService.generateCertificatePdf(certificate);

        return mapToCertificateResponse(certificate);
    }

    public CertificateResponse getCertificate(UUID certificateId) {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> HorizonException.notFound("Certificate not found"));
        return mapToCertificateResponse(certificate);
    }

    public CertificateResponse verifyCertificate(String certificateNumber) {
        Certificate certificate = certificateRepository.findByCertificateNumber(certificateNumber)
                .orElseThrow(() -> HorizonException.notFound("Certificate not found"));

        if (certificate.getVerifiedAt() == null) {
            certificate.setVerifiedAt(LocalDateTime.now());
            certificateRepository.save(certificate);
        }

        return mapToCertificateResponse(certificate);
    }

    // ==================== Reviews ====================

    public ReviewResponse createReview(UUID userId, UUID courseId, CreateReviewRequest request) {
        // Check if user is enrolled and completed
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> HorizonException.forbidden("Must be enrolled to review"));

        if (reviewRepository.findByUserIdAndCourseId(userId, courseId).isPresent()) {
            throw HorizonException.conflict("Already reviewed this course");
        }

        Review review = Review.builder()
                .courseId(courseId)
                .userId(userId)
                .rating(request.getRating())
                .comment(request.getComment())
                .verifiedPurchase(enrollment.getStatus() == Enrollment.Status.COMPLETED)
                .build();

        review = reviewRepository.save(review);
        return mapToReviewResponse(review);
    }

    public PageResponse<ReviewResponse> getCourseReviews(UUID courseId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Review> reviews = reviewRepository.findByCourseId(courseId, pageable);
        return PageResponse.of(reviews.map(this::mapToReviewResponse));
    }

    public ReviewSummary getCourseReviewSummary(UUID courseId) {
        Double avgRating = reviewRepository.getAverageRatingByCourseId(courseId);
        Long count = reviewRepository.countByCourseId(courseId);

        return ReviewSummary.builder()
                .averageRating(avgRating != null ? avgRating : 0.0)
                .totalReviews(count != null ? count : 0)
                .build();
    }

    // ==================== Private Methods ====================

    private String generateCertificateNumber() {
        return String.format("HZN-%s-%06d",
                LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM")),
                (int) (Math.random() * 1000000));
    }

    private String generateVerificationHash(String certificateNumber) {
        // In production, use proper cryptographic hash
        return java.util.Base64.getEncoder().encodeToString(
                (certificateNumber + System.currentTimeMillis()).getBytes());
    }

    private EnrollmentResponse mapToEnrollmentResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .userId(enrollment.getUserId())
                .courseId(enrollment.getCourseId())
                .status(enrollment.getStatus())
                .progressPercentage(enrollment.getProgressPercentage())
                .completedChapterIds(enrollment.getCompletedChapterIds())
                .currentChapterId(enrollment.getCurrentChapterId())
                .certificateId(enrollment.getCertificateId())
                .enrolledAt(enrollment.getEnrolledAt())
                .completedAt(enrollment.getCompletedAt())
                .lastAccessedAt(enrollment.getLastAccessedAt())
                .createdAt(enrollment.getCreatedAt())
                .updatedAt(enrollment.getUpdatedAt())
                .build();
    }

    private CertificateResponse mapToCertificateResponse(Certificate certificate) {
        return CertificateResponse.builder()
                .id(certificate.getId())
                .userId(certificate.getUserId())
                .courseId(certificate.getCourseId())
                .enrollmentId(certificate.getEnrollmentId())
                .certificateNumber(certificate.getCertificateNumber())
                .pdfUrl(certificate.getPdfUrl())
                .issuedAt(certificate.getIssuedAt())
                .verifiedAt(certificate.getVerifiedAt())
                .verificationHash(certificate.getVerificationHash())
                .createdAt(certificate.getCreatedAt())
                .build();
    }

    private ReviewResponse mapToReviewResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .courseId(review.getCourseId())
                .userId(review.getUserId())
                .rating(review.getRating())
                .comment(review.getComment())
                .verifiedPurchase(review.getVerifiedPurchase())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    private ReviewSummary mapToReviewSummary(Review review) {
        return ReviewSummary.builder()
                .averageRating(review.getRating().doubleValue())
                .totalReviews(1L)
                .build();
    }
}