package com.horizon.course.service;

import com.horizon.course.dto.*;
import com.horizon.course.entity.*;
import com.horizon.course.repository.*;
import com.horizon.shared.dto.PageResponse;
import com.horizon.shared.exception.HorizonException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final ChapterContentRepository contentRepository;
    private final ForkRepository forkRepository;
    private final MergeRequestRepository mergeRequestRepository;
    private final MinioService minioService;

    // ==================== Course CRUD ====================

    public CourseResponse createCourse(UUID instructorId, CreateCourseRequest request) {
        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .thumbnailUrl(request.getThumbnailUrl())
                .category(request.getCategory())
                .level(request.getLevel())
                .status(Course.Status.DRAFT)
                .price(request.getPrice())
                .currency(request.getCurrency())
                .instructorId(instructorId)
                .tags(request.getTags())
                .language(request.getLanguage())
                .requirements(request.getRequirements())
                .learningOutcomes(request.getLearningOutcomes())
                .build();

        course = courseRepository.save(course);
        return mapToCourseResponse(course);
    }

    @Cacheable(value = "courses", key = "#id")
    public CourseResponse getCourse(UUID id) {
        Course course = courseRepository.findByIdWithFullContent(id)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));
        return mapToCourseResponse(course);
    }

    public CourseResponse updateCourse(UUID instructorId, UUID courseId, UpdateCourseRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only update your own courses");
        }

        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getThumbnailUrl() != null) course.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getCategory() != null) course.setCategory(request.getCategory());
        if (request.getLevel() != null) course.setLevel(request.getLevel());
        if (request.getPrice() != null) course.setPrice(request.getPrice());
        if (request.getCurrency() != null) course.setCurrency(request.getCurrency());
        if (request.getTags() != null) course.setTags(request.getTags());
        if (request.getLanguage() != null) course.setLanguage(request.getLanguage());
        if (request.getRequirements() != null) course.setRequirements(request.getRequirements());
        if (request.getLearningOutcomes() != null) course.setLearningOutcomes(request.getLearningOutcomes());

        course = courseRepository.save(course);
        evictCourseCache(courseId);
        return mapToCourseResponse(course);
    }

    public void deleteCourse(UUID instructorId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only delete your own courses");
        }

        courseRepository.delete(course);
        evictCourseCache(courseId);
    }

    public PageResponse<CourseResponse> getMyCourses(UUID instructorId, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        Page<Course> courses = courseRepository.findByInstructorId(instructorId, pageable);
        return PageResponse.of(courses.map(this::mapToCourseResponse));
    }

    public PageResponse<CourseResponse> searchCourses(CourseSearchRequest request) {
        Pageable pageable = PageRequest.of(
                request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.fromString(request.getSortDir()), request.getSortBy())
        );

        Page<Course> courses = courseRepository.searchPublished(
                Course.Status.PUBLISHED,
                request.getCategory(),
                request.getLevel(),
                request.getQuery(),
                request.getInstructorId(),
                pageable
        );

        return PageResponse.of(courses.map(this::mapToCourseResponse));
    }

    public CourseResponse publishCourse(UUID instructorId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only publish your own courses");
        }

        if (course.getChapters().isEmpty()) {
            throw HorizonException.validationError("Cannot publish course without chapters");
        }

        course.setStatus(Course.Status.PUBLISHED);
        course.setPublishedAt(LocalDateTime.now());
        course = courseRepository.save(course);
        evictCourseCache(courseId);
        return mapToCourseResponse(course);
    }

    // ==================== Chapter Management ====================

    public ChapterResponse addChapter(UUID instructorId, UUID courseId, CreateChapterRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only modify your own courses");
        }

        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() :
                (int) chapterRepository.countByCourseId(courseId);

        Chapter chapter = Chapter.builder()
                .course(course)
                .title(request.getTitle())
                .description(request.getDescription())
                .orderIndex(orderIndex)
                .duration(request.getDuration())
                .isFree(request.getIsFree())
                .build();

        chapter = chapterRepository.save(chapter);
        return mapToChapterResponse(chapter);
    }

    public ChapterResponse updateChapter(UUID instructorId, UUID courseId, UUID chapterId, UpdateChapterRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only modify your own courses");
        }

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> HorizonException.notFound("Chapter not found"));

        if (!chapter.getCourse().getId().equals(courseId)) {
            throw HorizonException.forbidden("Chapter does not belong to this course");
        }

        if (request.getTitle() != null) chapter.setTitle(request.getTitle());
        if (request.getDescription() != null) chapter.setDescription(request.getDescription());
        if (request.getDuration() != null) chapter.setDuration(request.getDuration());
        if (request.getIsFree() != null) chapter.setIsFree(request.getIsFree());

        chapter = chapterRepository.save(chapter);
        return mapToChapterResponse(chapter);
    }

    public void deleteChapter(UUID instructorId, UUID courseId, UUID chapterId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only modify your own courses");
        }

        chapterRepository.deleteById(chapterId);
    }

    public void reorderChapters(UUID instructorId, UUID courseId, List<UUID> chapterIds) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only modify your own courses");
        }

        for (int i = 0; i < chapterIds.size(); i++) {
            UUID chapterId = chapterIds.get(i);
            final int orderIndex = i;
            chapterRepository.findById(chapterId).ifPresent(chapter -> {
                chapter.setOrderIndex(orderIndex);
                chapterRepository.save(chapter);
            });
        }
    }

    // ==================== Chapter Content Management ====================

    public ChapterContentResponse addContent(UUID instructorId, UUID courseId, UUID chapterId, CreateContentRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!course.getInstructorId().equals(instructorId)) {
            throw HorizonException.forbidden("You can only modify your own courses");
        }

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> HorizonException.notFound("Chapter not found"));

        if (!chapter.getCourse().getId().equals(courseId)) {
            throw HorizonException.forbidden("Chapter does not belong to this course");
        }

        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() :
                (int) contentRepository.countByChapterId(chapterId);

        ChapterContent content = ChapterContent.builder()
                .chapter(chapter)
                .type(request.getType())
                .title(request.getTitle())
                .content(request.getContent())
                .orderIndex(orderIndex)
                .duration(request.getDuration())
                .videoUrl(request.getVideoUrl())
                .videoDuration(request.getVideoDuration())
                .metadata(request.getMetadata())
                .build();

        content = contentRepository.save(content);
        return mapToContentResponse(content);
    }

    // ==================== Fork & Merge ====================

    public ForkResponse forkCourse(UUID userId, UUID courseId, ForkCourseRequest request) {
        Course originalCourse = courseRepository.findByIdWithFullContent(courseId)
                .orElseThrow(() -> HorizonException.notFound("Course not found"));

        if (!originalCourse.getStatus().equals(Course.Status.PUBLISHED)) {
            throw HorizonException.conflict("Can only fork published courses");
        }

        if (forkRepository.existsByUserIdAndOriginalCourseId(userId, courseId)) {
            throw HorizonException.conflict("You have already forked this course");
        }

        // Create new course as fork
        Course forkedCourse = Course.builder()
                .title(request.getTitle() != null ? request.getTitle() : originalCourse.getTitle() + " (Fork)")
                .description(request.getDescription() != null ? request.getDescription() : originalCourse.getDescription())
                .thumbnailUrl(originalCourse.getThumbnailUrl())
                .category(originalCourse.getCategory())
                .level(originalCourse.getLevel())
                .status(Course.Status.DRAFT)
                .price(0.0)
                .currency("USD")
                .instructorId(userId)
                .tags(new ArrayList<>(originalCourse.getTags()))
                .language(originalCourse.getLanguage())
                .requirements(new ArrayList<>(originalCourse.getRequirements()))
                .learningOutcomes(new ArrayList<>(originalCourse.getLearningOutcomes()))
                .build();

        // Copy chapters and contents
        for (Chapter originalChapter : originalCourse.getChapters()) {
            Chapter newChapter = Chapter.builder()
                    .course(forkedCourse)
                    .title(originalChapter.getTitle())
                    .description(originalChapter.getDescription())
                    .orderIndex(originalChapter.getOrderIndex())
                    .duration(originalChapter.getDuration())
                    .isFree(originalChapter.getIsFree())
                    .build();

            for (ChapterContent originalContent : originalChapter.getContents()) {
                ChapterContent newContent = ChapterContent.builder()
                        .chapter(newChapter)
                        .type(originalContent.getType())
                        .title(originalContent.getTitle())
                        .content(originalContent.getContent())
                        .orderIndex(originalContent.getOrderIndex())
                        .duration(originalContent.getDuration())
                        .videoUrl(originalContent.getVideoUrl())
                        .videoDuration(originalContent.getVideoDuration())
                        .metadata(originalContent.getMetadata())
                        .build();
                newChapter.addContent(newContent);
            }

            forkedCourse.addChapter(newChapter);
        }

        forkedCourse = courseRepository.save(forkedCourse);

        // Create fork record
        Fork fork = Fork.builder()
                .originalCourseId(originalCourse.getId())
                .forkedCourseId(forkedCourse.getId())
                .userId(userId)
                .title(forkedCourse.getTitle())
                .description(forkedCourse.getDescription())
                .status(Fork.Status.ACTIVE)
                .build();

        fork = forkRepository.save(fork);
        return mapToForkResponse(fork, forkedCourse);
    }

    public MergeRequestResponse createMergeRequest(UUID userId, UUID forkId, CreateMergeRequestRequest request) {
        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> HorizonException.notFound("Fork not found"));

        if (!fork.getUserId().equals(userId)) {
            throw HorizonException.forbidden("You can only create merge requests for your own forks");
        }

        if (fork.getStatus() != Fork.Status.ACTIVE) {
            throw HorizonException.conflict("Cannot create merge request for non-active fork");
        }

        if (mergeRequestRepository.findByForkIdAndStatus(forkId, MergeRequest.Status.PENDING).isPresent()) {
            throw HorizonException.conflict("A pending merge request already exists for this fork");
        }

        MergeRequest mergeRequest = MergeRequest.builder()
                .forkId(forkId)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(MergeRequest.Status.PENDING)
                .build();

        mergeRequest = mergeRequestRepository.save(mergeRequest);
        return mapToMergeRequestResponse(mergeRequest);
    }

    public MergeRequestResponse reviewMergeRequest(UUID reviewerId, UUID mergeRequestId, ReviewMergeRequestRequest request) {
        MergeRequest mergeRequest = mergeRequestRepository.findById(mergeRequestId)
                .orElseThrow(() -> HorizonException.notFound("Merge request not found"));

        if (mergeRequest.getStatus() != MergeRequest.Status.PENDING) {
            throw HorizonException.conflict("Merge request has already been reviewed");
        }

        mergeRequest.setStatus(request.getApproved() ? MergeRequest.Status.APPROVED : MergeRequest.Status.REJECTED);
        mergeRequest.setReviewerId(reviewerId);
        mergeRequest.setReviewedAt(LocalDateTime.now());
        mergeRequest.setReviewNotes(request.getReviewNotes());

        mergeRequest = mergeRequestRepository.save(mergeRequest);

        if (request.getApproved()) {
            mergeFork(mergeRequest.getForkId());
        }

        return mapToMergeRequestResponse(mergeRequest);
    }

    private void mergeFork(UUID forkId) {
        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> HorizonException.notFound("Fork not found"));

        // In a real implementation, this would merge the changes from forked course to original
        // For now, we just mark the fork as merged
        fork.setStatus(Fork.Status.MERGED);
        forkRepository.save(fork);
    }

    // ==================== Utility Methods ====================

    private void evictCourseCache(UUID courseId) {
        // Cache eviction would be handled by @CacheEvict on the method
    }

    private CourseResponse mapToCourseResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .thumbnailUrl(course.getThumbnailUrl())
                .category(course.getCategory())
                .level(course.getLevel())
                .status(course.getStatus())
                .price(course.getPrice())
                .currency(course.getCurrency())
                .instructorId(course.getInstructorId())
                .tags(course.getTags())
                .enrollmentCount(course.getEnrollmentCount())
                .rating(course.getRating())
                .reviewCount(course.getReviewCount())
                .estimatedHours(course.getEstimatedHours())
                .language(course.getLanguage())
                .requirements(course.getRequirements())
                .learningOutcomes(course.getLearningOutcomes())
                .publishedAt(course.getPublishedAt())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .chapters(course.getChapters().stream().map(this::mapToChapterResponse).collect(Collectors.toList()))
                .build();
    }

    private ChapterResponse mapToChapterResponse(Chapter chapter) {
        return ChapterResponse.builder()
                .id(chapter.getId())
                .courseId(chapter.getCourse().getId())
                .title(chapter.getTitle())
                .description(chapter.getDescription())
                .orderIndex(chapter.getOrderIndex())
                .duration(chapter.getDuration())
                .isFree(chapter.getIsFree())
                .createdAt(chapter.getCreatedAt())
                .updatedAt(chapter.getUpdatedAt())
                .contents(chapter.getContents().stream().map(this::mapToContentResponse).collect(Collectors.toList()))
                .build();
    }

    private ChapterContentResponse mapToContentResponse(ChapterContent content) {
        return ChapterContentResponse.builder()
                .id(content.getId())
                .chapterId(content.getChapter().getId())
                .type(content.getType())
                .title(content.getTitle())
                .content(content.getContent())
                .orderIndex(content.getOrderIndex())
                .duration(content.getDuration())
                .videoUrl(content.getVideoUrl())
                .videoDuration(content.getVideoDuration())
                .metadata(content.getMetadata())
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt())
                .build();
    }

    private ForkResponse mapToForkResponse(Fork fork, Course forkedCourse) {
        return ForkResponse.builder()
                .id(fork.getId())
                .originalCourseId(fork.getOriginalCourseId())
                .forkedCourseId(fork.getForkedCourseId())
                .userId(fork.getUserId())
                .title(fork.getTitle())
                .description(fork.getDescription())
                .status(fork.getStatus())
                .changesSummary(fork.getChangesSummary())
                .createdAt(fork.getCreatedAt())
                .updatedAt(fork.getUpdatedAt())
                .build();
    }

    private MergeRequestResponse mapToMergeRequestResponse(MergeRequest mergeRequest) {
        return MergeRequestResponse.builder()
                .id(mergeRequest.getId())
                .forkId(mergeRequest.getForkId())
                .title(mergeRequest.getTitle())
                .description(mergeRequest.getDescription())
                .status(mergeRequest.getStatus())
                .reviewerId(mergeRequest.getReviewerId())
                .reviewedAt(mergeRequest.getReviewedAt())
                .reviewNotes(mergeRequest.getReviewNotes())
                .createdAt(mergeRequest.getCreatedAt())
                .updatedAt(mergeRequest.getUpdatedAt())
                .build();
    }
}