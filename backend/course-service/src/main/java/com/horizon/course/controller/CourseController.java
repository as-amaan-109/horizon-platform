package com.horizon.course.controller;

import com.horizon.course.dto.*;
import com.horizon.course.service.CourseService;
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
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    // ==================== Course CRUD ====================

    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCourseRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.createCourse(instructorId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourse(@PathVariable UUID id) {
        return ResponseEntity.ok(courseService.getCourse(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCourseRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.updateCourse(instructorId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        courseService.deleteCourse(instructorId, id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-courses")
    public ResponseEntity<com.horizon.shared.dto.PageResponse<CourseResponse>> getMyCourses(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.getMyCourses(instructorId, page, size, sortBy, sortDir));
    }

    @GetMapping
    public ResponseEntity<com.horizon.shared.dto.PageResponse<CourseResponse>> searchCourses(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) com.horizon.course.entity.Course.Level level,
            @RequestParam(required = false) UUID instructorId,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer minRating,
            @RequestParam(defaultValue = "publishedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        CourseSearchRequest request = CourseSearchRequest.builder()
                .query(query)
                .category(category)
                .level(level)
                .instructorId(instructorId)
                .tags(tags)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .minRating(minRating)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .page(page)
                .size(size)
                .build();

        return ResponseEntity.ok(courseService.searchCourses(request));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<CourseResponse> publishCourse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.publishCourse(instructorId, id));
    }

    // ==================== Chapter Management ====================

    @PostMapping("/{courseId}/chapters")
    public ResponseEntity<ChapterResponse> addChapter(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @Valid @RequestBody CreateChapterRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.addChapter(instructorId, courseId, request));
    }

    @PutMapping("/{courseId}/chapters/{chapterId}")
    public ResponseEntity<ChapterResponse> updateChapter(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @PathVariable UUID chapterId,
            @Valid @RequestBody UpdateChapterRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.updateChapter(instructorId, courseId, chapterId, request));
    }

    @DeleteMapping("/{courseId}/chapters/{chapterId}")
    public ResponseEntity<Void> deleteChapter(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @PathVariable UUID chapterId) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        courseService.deleteChapter(instructorId, courseId, chapterId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{courseId}/chapters/reorder")
    public ResponseEntity<Void> reorderChapters(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @RequestBody List<UUID> chapterIds) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        courseService.reorderChapters(instructorId, courseId, chapterIds);
        return ResponseEntity.ok().build();
    }

    // ==================== Chapter Content Management ====================

    @PostMapping("/{courseId}/chapters/{chapterId}/contents")
    public ResponseEntity<ChapterContentResponse> addContent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @PathVariable UUID chapterId,
            @Valid @RequestBody CreateContentRequest request) {
        UUID instructorId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.addContent(instructorId, courseId, chapterId, request));
    }

    // ==================== Fork & Merge ====================

    @PostMapping("/{courseId}/fork")
    public ResponseEntity<ForkResponse> forkCourse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID courseId,
            @Valid @RequestBody ForkCourseRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.forkCourse(userId, courseId, request));
    }

    @GetMapping("/forks/my")
    public ResponseEntity<List<ForkResponse>> getMyForks(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        // Would need to add this method to service
        return ResponseEntity.ok(List.of());
    }

    @PostMapping("/forks/{forkId}/merge-requests")
    public ResponseEntity<MergeRequestResponse> createMergeRequest(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID forkId,
            @Valid @RequestBody CreateMergeRequestRequest request) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.createMergeRequest(userId, forkId, request));
    }

    @GetMapping("/merge-requests/review")
    public ResponseEntity<List<MergeRequestResponse>> getMergeRequestsToReview(
            @AuthenticationPrincipal Jwt jwt) {
        UUID reviewerId = UUID.fromString(jwt.getClaim("userId"));
        // Would need to add this method to service
        return ResponseEntity.ok(List.of());
    }

    @PostMapping("/merge-requests/{mergeRequestId}/review")
    public ResponseEntity<MergeRequestResponse> reviewMergeRequest(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID mergeRequestId,
            @Valid @RequestBody ReviewMergeRequestRequest request) {
        UUID reviewerId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(courseService.reviewMergeRequest(reviewerId, mergeRequestId, request));
    }
}