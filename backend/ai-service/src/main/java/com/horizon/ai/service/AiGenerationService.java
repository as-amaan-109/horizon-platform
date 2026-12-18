
package com.horizon.ai.service;

import com.horizon.ai.dto.*;
import com.horizon.ai.entity.AiGeneration;
import com.horizon.ai.entity.CareerPath;
import com.horizon.ai.entity.TutorConversation;
import com.horizon.ai.repository.AiGenerationRepository;
import com.horizon.ai.repository.CareerPathRepository;
import com.horizon.ai.repository.TutorConversationRepository;
import com.horizon.shared.exception.HorizonException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AiGenerationService {

    private final AiGenerationRepository generationRepository;
    private final CareerPathRepository careerPathRepository;
    private final TutorConversationRepository conversationRepository;
    private final ChatClient chatClient;
    private final PromptTemplates promptTemplates;

    // ==================== AI Provider Configuration ====================

    @Value("${ai.provider:google-genai}")
    private String aiProvider;

    @Value("${spring.ai.google.genai.chat.options.model:gemini-2.5-flash}")
    private String geminiModel;

    @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}")
    private String openAiModel;

    private String getActiveModel() {
        if ("openai".equalsIgnoreCase(aiProvider)) {
            return openAiModel;
        }

        return geminiModel;
    }

    // ==================== Course Generation ====================

    public AiGenerationResponse generateCourse(
            UUID userId,
            GenerateCourseRequest request) {

        AiGeneration generation = createGenerationRecord(
                userId,
                AiGeneration.GenerationType.COURSE_GENERATION,
                request.getPrompt(),
                null,
                request.getCourseId(),
                null);

        try {
            generation.setStatus(AiGeneration.Status.PROCESSING);
            generationRepository.save(generation);

            String prompt = promptTemplates.getCourseGenerationPrompt(request);

            PromptTemplate template = new PromptTemplate(prompt);

            Prompt filledPrompt = template.create(Map.of(
                    "topic", request.getTopic(),
                    "level", request.getLevel(),
                    "duration", request.getDuration(),
                    "targetAudience", request.getTargetAudience(),
                    "prerequisites", request.getPrerequisites()));

            String result = chatClient.prompt(filledPrompt)
                    .call()
                    .content();

            generation.setStatus(AiGeneration.Status.COMPLETED);
            generation.setResult(result);
            generation.setModelUsed(getActiveModel());

            generation.setPromptTokens(estimateTokens(prompt));
            generation.setCompletionTokens(estimateTokens(result));

            generation.setTotalTokens(
                    generation.getPromptTokens()
                            + generation.getCompletionTokens());

            generationRepository.save(generation);

            return mapToResponse(generation);

        } catch (Exception e) {

            log.error("Course generation failed", e);

            generation.setStatus(AiGeneration.Status.FAILED);
            generation.setErrorMessage(e.getMessage());

            generationRepository.save(generation);

            throw HorizonException.internalError(
                    "AI generation failed: " + e.getMessage());
        }
    }

    // ==================== Chapter Content Generation ====================

    public AiGenerationResponse generateChapterContent(
            UUID userId,
            GenerateChapterContentRequest request) {

        AiGeneration generation = createGenerationRecord(
                userId,
                AiGeneration.GenerationType.CHAPTER_CONTENT,
                request.getPrompt(),
                request.getChapterDescription(),
                request.getCourseId(),
                request.getChapterId());

        try {
            generation.setStatus(AiGeneration.Status.PROCESSING);
            generationRepository.save(generation);

            String prompt = promptTemplates.getChapterContentPrompt(request);

            PromptTemplate template = new PromptTemplate(prompt);

            Prompt filledPrompt = template.create(Map.of(
                    "courseTitle", request.getCourseTitle(),
                    "chapterTitle", request.getChapterTitle(),
                    "chapterDescription", request.getChapterDescription(),
                    "learningObjectives", request.getLearningObjectives(),
                    "contentType", request.getContentType(),
                    "previousContent", request.getPreviousContent()));

            String result = chatClient.prompt(filledPrompt)
                    .call()
                    .content();

            generation.setStatus(AiGeneration.Status.COMPLETED);
            generation.setResult(result);
            generation.setModelUsed(getActiveModel());

            generation.setPromptTokens(estimateTokens(prompt));
            generation.setCompletionTokens(estimateTokens(result));

            generation.setTotalTokens(
                    generation.getPromptTokens()
                            + generation.getCompletionTokens());

            generationRepository.save(generation);

            return mapToResponse(generation);

        } catch (Exception e) {

            log.error("Chapter content generation failed", e);

            generation.setStatus(AiGeneration.Status.FAILED);
            generation.setErrorMessage(e.getMessage());

            generationRepository.save(generation);

            throw HorizonException.internalError(
                    "AI generation failed: " + e.getMessage());
        }
    }

    // ==================== Career Path Generation ====================

    public CareerPathResponse generateCareerPath(
            UUID userId,
            GenerateCareerPathRequest request) {

        AiGeneration generation = createGenerationRecord(
                userId,
                AiGeneration.GenerationType.CAREER_PATH,
                request.getPrompt(),
                null,
                null,
                null);

        try {
            generation.setStatus(AiGeneration.Status.PROCESSING);
            generationRepository.save(generation);

            String prompt = promptTemplates.getCareerPathPrompt(request);

            PromptTemplate template = new PromptTemplate(prompt);

            Prompt filledPrompt = template.create(Map.of(
                    "currentRole", request.getCurrentRole(),
                    "targetRole", request.getTargetRole(),
                    "currentSkills", String.join(", ", request.getCurrentSkills()),
                    "interests", String.join(", ", request.getInterests()),
                    "timeCommitment", request.getTimeCommitment()));

            String result = chatClient.prompt(filledPrompt)
                    .call()
                    .content();

            CareerPath careerPath = parseCareerPathResult(result, userId);

            careerPath = careerPathRepository.save(careerPath);

            generation.setStatus(AiGeneration.Status.COMPLETED);
            generation.setResult(result);
            generation.setModelUsed(getActiveModel());

            generationRepository.save(generation);

            return mapToCareerPathResponse(careerPath);

        } catch (Exception e) {

            log.error("Career path generation failed", e);

            generation.setStatus(AiGeneration.Status.FAILED);
            generation.setErrorMessage(e.getMessage());

            generationRepository.save(generation);

            throw HorizonException.internalError(
                    "AI generation failed: " + e.getMessage());
        }
    }

    // ==================== Assessment Questions Generation ====================

    public AiGenerationResponse generateAssessmentQuestions(
            UUID userId,
            GenerateAssessmentRequest request) {

        AiGeneration generation = createGenerationRecord(
                userId,
                AiGeneration.GenerationType.ASSESSMENT_QUESTIONS,
                request.getPrompt(),
                null,
                request.getCourseId(),
                null);

        try {
            generation.setStatus(AiGeneration.Status.PROCESSING);
            generationRepository.save(generation);

            String prompt = promptTemplates.getAssessmentPrompt(request);

            PromptTemplate template = new PromptTemplate(prompt);

            Prompt filledPrompt = template.create(Map.of(
                    "courseTitle", request.getCourseTitle(),
                    "chapterTitle", request.getChapterTitle(),
                    "contentSummary", request.getContentSummary(),
                    "questionCount", request.getQuestionCount(),
                    "difficulty", request.getDifficulty(),
                    "questionTypes", request.getQuestionTypes() == null
                            ? ""
                            : request.getQuestionTypes().stream()
                                    .map(Enum::name)
                                    .collect(java.util.stream.Collectors.joining(", "))));

            String result = chatClient.prompt(filledPrompt)
                    .call()
                    .content();

            generation.setStatus(AiGeneration.Status.COMPLETED);
            generation.setResult(result);
            generation.setModelUsed(getActiveModel());

            generation.setPromptTokens(estimateTokens(prompt));
            generation.setCompletionTokens(estimateTokens(result));

            generation.setTotalTokens(
                    generation.getPromptTokens()
                            + generation.getCompletionTokens());

            generationRepository.save(generation);

            return mapToResponse(generation);

        } catch (Exception e) {

            log.error("Assessment generation failed", e);

            generation.setStatus(AiGeneration.Status.FAILED);
            generation.setErrorMessage(e.getMessage());

            generationRepository.save(generation);

            throw HorizonException.internalError(
                    "AI generation failed: " + e.getMessage());
        }
    }

    // ==================== AI Tutor ====================

    public TutorResponse askTutor(
            UUID userId,
            TutorRequest request) {

        TutorConversation conversation = conversationRepository.findByUserIdAndCourseId(
                userId,
                request.getCourseId()).orElseGet(
                        () -> createNewConversation(
                                userId,
                                request.getCourseId(),
                                request.getChapterId()));

        TutorConversation.TutorMessage userMessage = TutorConversation.TutorMessage.builder()
                .role("user")
                .content(request.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        conversation.getMessages().add(userMessage);

        String context = buildTutorContext(request);

        String systemPrompt = promptTemplates.getTutorSystemPrompt();

        String userPrompt = promptTemplates.getTutorUserPrompt(
                request.getMessage(),
                context);

        Prompt prompt = new Prompt(List.of(
                new SystemMessage(systemPrompt),
                new UserMessage(userPrompt)));

        String aiResponse = chatClient.prompt(prompt)
                .call()
                .content();

        TutorConversation.TutorMessage assistantMessage = TutorConversation.TutorMessage.builder()
                .role("assistant")
                .content(aiResponse)
                .timestamp(LocalDateTime.now())
                .modelUsed(getActiveModel())
                .tokens(estimateTokens(aiResponse))
                .build();

        conversation.getMessages().add(assistantMessage);

        conversationRepository.save(conversation);

        return TutorResponse.builder()
                .conversationId(conversation.getId())
                .response(aiResponse)
                .build();
    }

    public TutorConversationResponse getConversation(UUID conversationId) {

        TutorConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> HorizonException.notFound(
                        "Conversation not found"));

        return mapToConversationResponse(conversation);
    }

    public List<TutorConversationResponse> getUserConversations(UUID userId) {

        return conversationRepository
                .findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::mapToConversationResponse)
                .toList();
    }

    // ==================== History ====================

    public List<AiGenerationResponse> getGenerationHistory(UUID userId) {

        return generationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== Private Methods ====================

    private AiGeneration createGenerationRecord(
            UUID userId,
            AiGeneration.GenerationType type,
            String prompt,
            String context,
            UUID courseId,
            UUID chapterId) {

        AiGeneration generation = AiGeneration.builder()
                .userId(userId)
                .generationType(type)
                .prompt(prompt)
                .context(context)
                .courseId(courseId)
                .chapterId(chapterId)
                .status(AiGeneration.Status.PENDING)
                .build();

        return generationRepository.save(generation);
    }

    private TutorConversation createNewConversation(
            UUID userId,
            UUID courseId,
            UUID chapterId) {

        return TutorConversation.builder()
                .userId(userId)
                .courseId(courseId)
                .chapterId(chapterId)
                .title("New Conversation")
                .messages(new java.util.ArrayList<>())
                .build();
    }

    private String buildTutorContext(TutorRequest request) {

        // Course context can later be retrieved using RAG.
        return "Course context would be retrieved here using RAG.";
    }

    private CareerPath parseCareerPathResult(
            String result,
            UUID userId) {

        // In a real implementation, parse JSON from AI response.
        return CareerPath.builder()
                .userId(userId)
                .title("AI Generated Career Path")
                .description(result)
                .skills(List.of("Skill 1", "Skill 2", "Skill 3"))
                .estimatedMonths(6)
                .salaryRange(
                        CareerPath.SalaryRange.builder()
                                .min(50000.0)
                                .max(120000.0)
                                .currency("USD")
                                .build())
                .demandLevel(CareerPath.DemandLevel.HIGH)
                .build();
    }

    private int estimateTokens(String text) {

        return text.length() / 4;
    }

    private AiGenerationResponse mapToResponse(AiGeneration generation) {

        return AiGenerationResponse.builder()
                .id(generation.getId())
                .generationType(generation.getGenerationType())
                .prompt(generation.getPrompt())
                .result(generation.getResult())
                .status(generation.getStatus())
                .modelUsed(generation.getModelUsed())
                .promptTokens(generation.getPromptTokens())
                .completionTokens(generation.getCompletionTokens())
                .totalTokens(generation.getTotalTokens())
                .errorMessage(generation.getErrorMessage())
                .courseId(generation.getCourseId())
                .chapterId(generation.getChapterId())
                .createdAt(generation.getCreatedAt())
                .build();
    }

    private CareerPathResponse mapToCareerPathResponse(CareerPath careerPath) {

        return CareerPathResponse.builder()
                .id(careerPath.getId())
                .title(careerPath.getTitle())
                .description(careerPath.getDescription())
                .skills(careerPath.getSkills())
                .courseIds(careerPath.getCourseIds())
                .estimatedMonths(careerPath.getEstimatedMonths())
                .salaryRange(careerPath.getSalaryRange())
                .demandLevel(careerPath.getDemandLevel())
                .createdAt(careerPath.getCreatedAt())
                .build();
    }

    private TutorConversationResponse mapToConversationResponse(
            TutorConversation conversation) {

        return TutorConversationResponse.builder()
                .id(conversation.getId())
                .courseId(conversation.getCourseId())
                .chapterId(conversation.getChapterId())
                .title(conversation.getTitle())
                .messages(conversation.getMessages())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }
}
