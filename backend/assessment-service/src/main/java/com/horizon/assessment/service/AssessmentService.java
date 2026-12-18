package com.horizon.assessment.service;

import com.horizon.assessment.dto.*;
import com.horizon.assessment.entity.*;
import com.horizon.assessment.repository.*;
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
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final AttemptRepository attemptRepository;

    // ==================== Assessment CRUD ====================

    public AssessmentResponse createAssessment(UUID instructorId, CreateAssessmentRequest request) {
        Assessment assessment = Assessment.builder()
                .courseId(request.getCourseId())
                .chapterId(request.getChapterId())
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .passingScore(request.getPassingScore())
                .timeLimitMinutes(request.getTimeLimitMinutes())
                .maxAttempts(request.getMaxAttempts())
                .shuffleQuestions(request.getShuffleQuestions())
                .showCorrectAnswers(request.getShowCorrectAnswers())
                .build();

        assessment = assessmentRepository.save(assessment);
        return mapToAssessmentResponse(assessment);
    }

    public AssessmentResponse getAssessment(UUID id) {
        Assessment assessment = assessmentRepository.findByIdWithFullContent(id)
                .orElseThrow(() -> HorizonException.notFound("Assessment not found"));
        return mapToAssessmentResponse(assessment);
    }

    public AssessmentResponse updateAssessment(UUID id, UpdateAssessmentRequest request) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> HorizonException.notFound("Assessment not found"));

        if (request.getTitle() != null) assessment.setTitle(request.getTitle());
        if (request.getDescription() != null) assessment.setDescription(request.getDescription());
        if (request.getType() != null) assessment.setType(request.getType());
        if (request.getPassingScore() != null) assessment.setPassingScore(request.getPassingScore());
        if (request.getTimeLimitMinutes() != null) assessment.setTimeLimitMinutes(request.getTimeLimitMinutes());
        if (request.getMaxAttempts() != null) assessment.setMaxAttempts(request.getMaxAttempts());
        if (request.getShuffleQuestions() != null) assessment.setShuffleQuestions(request.getShuffleQuestions());
        if (request.getShowCorrectAnswers() != null) assessment.setShowCorrectAnswers(request.getShowCorrectAnswers());

        assessment = assessmentRepository.save(assessment);
        return mapToAssessmentResponse(assessment);
    }

    public void deleteAssessment(UUID id) {
        assessmentRepository.deleteById(id);
    }

    public List<AssessmentResponse> getAssessmentsByCourse(UUID courseId) {
        return assessmentRepository.findByCourseIdWithQuestions(courseId)
                .stream()
                .map(this::mapToAssessmentResponse)
                .collect(Collectors.toList());
    }

    // ==================== Question Management ====================

    public QuestionResponse addQuestion(UUID assessmentId, CreateQuestionRequest request) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> HorizonException.notFound("Assessment not found"));

        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() :
                questionRepository.findByAssessmentIdOrderByOrderIndexAsc(assessmentId).size();

        Question question = Question.builder()
                .assessment(assessment)
                .type(request.getType())
                .text(request.getText())
                .codeTemplate(request.getCodeTemplate())
                .language(request.getLanguage())
                .correctAnswer(request.getCorrectAnswer())
                .explanation(request.getExplanation())
                .points(request.getPoints())
                .orderIndex(orderIndex)
                .difficulty(request.getDifficulty())
                .metadata(request.getMetadata())
                .build();

        if (request.getOptions() != null) {
            for (CreateOptionRequest optReq : request.getOptions()) {
                Option option = Option.builder()
                        .question(question)
                        .text(optReq.getText())
                        .isCorrect(optReq.getIsCorrect())
                        .orderIndex(optReq.getOrderIndex())
                        .explanation(optReq.getExplanation())
                        .build();
                question.addOption(option);
            }
        }

        question = questionRepository.save(question);
        return mapToQuestionResponse(question);
    }

    // ==================== Attempt Management ====================

    public AttemptResponse startAttempt(UUID userId, UUID assessmentId) {
        Assessment assessment = assessmentRepository.findByIdWithFullContent(assessmentId)
                .orElseThrow(() -> HorizonException.notFound("Assessment not found"));

        // Check attempt limits
        long attemptCount = attemptRepository.countAttemptsByUserAndStatuses(
                assessmentId, userId,
                List.of(Attempt.Status.SUBMITTED, Attempt.Status.GRADED)
        );

        if (attemptCount >= assessment.getMaxAttempts()) {
            throw HorizonException.conflict("Maximum attempts exceeded");
        }

        // Check for in-progress attempt
        List<Attempt.Status> inProgressStatuses = List.of(Attempt.Status.IN_PROGRESS);
        Optional<Attempt> existing = attemptRepository.findByAssessmentIdAndUserIdAndStatusIn(
                assessmentId, userId, inProgressStatuses);

        if (existing.isPresent()) {
            return mapToAttemptResponse(existing.get());
        }

        Attempt attempt = Attempt.builder()
                .assessmentId(assessmentId)
                .userId(userId)
                .status(Attempt.Status.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        attempt = attemptRepository.save(attempt);
        return mapToAttemptResponse(attempt);
    }

    public AttemptResponse submitAttempt(UUID userId, UUID attemptId, SubmitAttemptRequest request) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> HorizonException.notFound("Attempt not found"));

        if (!attempt.getUserId().equals(userId)) {
            throw HorizonException.forbidden("Not your attempt");
        }

        if (attempt.getStatus() != Attempt.Status.IN_PROGRESS) {
            throw HorizonException.conflict("Attempt already submitted");
        }

        Assessment assessment = assessmentRepository.findByIdWithFullContent(attempt.getAssessmentId())
                .orElseThrow(() -> HorizonException.notFound("Assessment not found"));

        // Grade the attempt
        int score = gradeAttempt(assessment, request.getAnswers());
        boolean passed = score >= assessment.getPassingScore();

        attempt.setAnswers(toJson(request.getAnswers()));
        attempt.setScore(score);
        attempt.setPassed(passed);
        attempt.setStatus(Attempt.Status.SUBMITTED);
        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setTimeSpentSeconds(request.getTimeSpentSeconds());

        attempt = attemptRepository.save(attempt);
        return mapToAttemptResponse(attempt);
    }

    public List<AttemptResponse> getUserAttempts(UUID userId, UUID assessmentId) {
        return attemptRepository.findByAssessmentIdAndUserId(assessmentId, userId)
                .stream()
                .map(this::mapToAttemptResponse)
                .collect(Collectors.toList());
    }

    public PageResponse<AttemptResponse> getAttemptHistory(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.of(attempts.map(this::mapToAttemptResponse));
    }

    // ==================== Grading ====================

    private int gradeAttempt(Assessment assessment, Map<String, Object> answers) {
        int totalScore = 0;
        int maxScore = 0;

        for (Question question : assessment.getQuestions()) {
            maxScore += question.getPoints();
            Object userAnswer = answers.get(question.getId().toString());

            if (userAnswer != null) {
                int questionScore = gradeQuestion(question, userAnswer);
                totalScore += questionScore;
            }
        }

        return maxScore > 0 ? (totalScore * 100) / maxScore : 0;
    }

    private int gradeQuestion(Question question, Object userAnswer) {
        return switch (question.getType()) {
            case SINGLE_CHOICE, TRUE_FALSE -> gradeSingleChoice(question, userAnswer);
            case MULTIPLE_CHOICE -> gradeMultipleChoice(question, userAnswer);
            case SHORT_ANSWER -> gradeShortAnswer(question, userAnswer);
            case CODE -> gradeCode(question, userAnswer);
            default -> 0;
        };
    }

    private int gradeSingleChoice(Question question, Object userAnswer) {
        String answerStr = userAnswer.toString();
        String correctStr = question.getCorrectAnswer();
        return answerStr.equals(correctStr) ? question.getPoints() : 0;
    }

    private int gradeMultipleChoice(Question question, Object userAnswer) {
        // Simplified - in reality would compare sets
        return 0;
    }

    private int gradeShortAnswer(Question question, Object userAnswer) {
        // Would use AI or keyword matching in production
        return 0;
    }

    private int gradeCode(Question question, Object userAnswer) {
        // Would run tests in production
        return 0;
    }

    // ==================== Utility ====================

    private String toJson(Map<String, Object> map) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private AssessmentResponse mapToAssessmentResponse(Assessment assessment) {
        return AssessmentResponse.builder()
                .id(assessment.getId())
                .courseId(assessment.getCourseId())
                .chapterId(assessment.getChapterId())
                .title(assessment.getTitle())
                .description(assessment.getDescription())
                .type(assessment.getType())
                .questions(assessment.getQuestions().stream().map(this::mapToQuestionResponse).collect(Collectors.toList()))
                .passingScore(assessment.getPassingScore())
                .timeLimitMinutes(assessment.getTimeLimitMinutes())
                .maxAttempts(assessment.getMaxAttempts())
                .shuffleQuestions(assessment.getShuffleQuestions())
                .showCorrectAnswers(assessment.getShowCorrectAnswers())
                .createdAt(assessment.getCreatedAt())
                .updatedAt(assessment.getUpdatedAt())
                .build();
    }

    private QuestionResponse mapToQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .assessmentId(question.getAssessment().getId())
                .type(question.getType())
                .text(question.getText())
                .codeTemplate(question.getCodeTemplate())
                .language(question.getLanguage())
                .options(question.getOptions().stream().map(this::mapToOptionResponse).collect(Collectors.toList()))
                .correctAnswer(question.getCorrectAnswer())
                .explanation(question.getExplanation())
                .points(question.getPoints())
                .orderIndex(question.getOrderIndex())
                .difficulty(question.getDifficulty())
                .metadata(question.getMetadata())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    private OptionResponse mapToOptionResponse(Option option) {
        return OptionResponse.builder()
                .id(option.getId())
                .questionId(option.getQuestion().getId())
                .text(option.getText())
                .isCorrect(option.getIsCorrect())
                .orderIndex(option.getOrderIndex())
                .explanation(option.getExplanation())
                .createdAt(option.getCreatedAt())
                .build();
    }

    private AttemptResponse mapToAttemptResponse(Attempt attempt) {
        return AttemptResponse.builder()
                .id(attempt.getId())
                .assessmentId(attempt.getAssessmentId())
                .userId(attempt.getUserId())
                .score(attempt.getScore())
                .passed(attempt.getPassed())
                .status(attempt.getStatus())
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .timeSpentSeconds(attempt.getTimeSpentSeconds())
                .createdAt(attempt.getCreatedAt())
                .build();
    }
}