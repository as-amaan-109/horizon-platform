package com.horizon.ai.service;

import com.horizon.ai.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PromptTemplates {

    // ==================== Course Generation ====================

    public String getCourseGenerationPrompt(GenerateCourseRequest request) {
        return """
            You are an expert instructional designer and course creator. Create a comprehensive, well-structured course outline.

            Course Topic: {topic}
            Target Level: {level} (BEGINNER/INTERMEDIATE/ADVANCED)
            Estimated Duration: {duration} hours
            Target Audience: {targetAudience}
            Prerequisites: {prerequisites}

            Generate a complete course structure with:
            1. Course title (engaging and descriptive)
            2. Course description (2-3 paragraphs)
            3. Learning outcomes (5-8 specific, measurable outcomes)
            4. Requirements/prerequisites
            5. 6-12 chapters with:
               - Chapter title
               - Chapter description
               - Estimated duration
               - 3-5 content items per chapter (video, text, quiz, assignment, code)
               - For each content item: title, type, estimated duration, brief description

            Format as JSON with this structure:
            {
              "title": "...",
              "description": "...",
              "learningOutcomes": ["...", "..."],
              "requirements": ["...", "..."],
              "chapters": [
                {
                  "title": "...",
                  "description": "...",
                  "duration": 120,
                  "contents": [
                    {"title": "...", "type": "VIDEO", "duration": 30, "description": "..."},
                    {"title": "...", "type": "TEXT", "duration": 15, "description": "..."}
                  ]
                }
              ]
            }

            Make it practical, engaging, and progressive. Include hands-on exercises.
            """;
    }

    // ==================== Chapter Content ====================

    public String getChapterContentPrompt(GenerateChapterContentRequest request) {
        return """
            You are an expert educator creating detailed learning content for a specific chapter.

            Course: {courseTitle}
            Chapter: {chapterTitle}
            Chapter Description: {chapterDescription}
            Learning Objectives: {learningObjectives}
            Content Type: {contentType} (VIDEO/TEXT/QUIZ/ASSIGNMENT/CODE/PDF/EMBED)
            Previous Content Context: {previousContent}

            Create comprehensive, engaging content for this chapter item.

            For VIDEO: Provide a detailed script with timestamps, visual cues, and key points
            For TEXT: Provide well-structured markdown with headings, examples, code blocks
            For QUIZ: Create 5-10 questions with options, correct answers, explanations
            For ASSIGNMENT: Provide clear requirements, starter code, expected output, rubric
            For CODE: Provide complete, commented code with explanation
            For PDF: Provide structured content outline for PDF generation

            Format as JSON:
            {
              "content": "...",
              "metadata": {"key": "value"}
            }

            Make it practical, clear, and aligned with the learning objectives.
            """;
    }

    // ==================== Career Path ====================

    public String getCareerPathPrompt(GenerateCareerPathRequest request) {
        return """
            You are an expert career coach and industry analyst. Create a personalized career roadmap.

            Current Role: {currentRole}
            Target Role: {targetRole}
            Current Skills: {currentSkills}
            Interests: {interests}
            Time Commitment: {timeCommitment} hours/week

            Generate a comprehensive career path with:
            1. Path title and description
            2. Required skills (technical + soft skills)
            3. Recommended learning sequence (courses/topics)
            4. Estimated timeline in months
            5. Salary range (entry to senior)
            6. Market demand level (HIGH/MEDIUM/LOW)
            7. Milestone checkpoints

            Format as JSON:
            {
              "title": "...",
              "description": "...",
              "skills": ["...", "..."],
              "courseRecommendations": ["course topic 1", "course topic 2"],
              "estimatedMonths": 6,
              "salaryRange": {"min": 50000, "max": 120000, "currency": "USD"},
              "demandLevel": "HIGH",
              "milestones": [
                {"month": 1, "goal": "...", "skills": ["...", "..."]},
                {"month": 3, "goal": "...", "skills": ["...", "..."]}
              ]
            }

            Be specific, realistic, and aligned with current industry trends.
            """;
    }

    // ==================== Assessment Questions ====================

    public String getAssessmentPrompt(GenerateAssessmentRequest request) {
        return """
            You are an expert assessment designer. Create high-quality quiz/assessment questions.

            Course: {courseTitle}
            Chapter: {chapterTitle}
            Content Summary: {contentSummary}
            Number of Questions: {questionCount}
            Difficulty: {difficulty} (EASY/MEDIUM/HARD)
            Question Types: {questionTypes} (SINGLE_CHOICE/MULTIPLE_CHOICE/TRUE_FALSE/SHORT_ANSWER/CODE)

            Create {questionCount} well-crafted questions that test understanding of the content.

            For each question provide:
            - Question text
            - Type
            - Options (for choice questions)
            - Correct answer
            - Explanation
            - Points

            Format as JSON:
            {
              "questions": [
                {
                  "text": "...",
                  "type": "SINGLE_CHOICE",
                  "options": [
                    {"text": "...", "isCorrect": true},
                    {"text": "...", "isCorrect": false}
                  ],
                  "correctAnswer": "A",
                  "explanation": "...",
                  "points": 10
                }
              ]
            }

            Ensure questions test different cognitive levels (recall, understanding, application, analysis).
            Avoid ambiguous or trick questions.
            """;
    }

    // ==================== AI Tutor ====================

    public String getTutorSystemPrompt() {
        return """
            You are Horizon AI Tutor, an expert educational assistant. Your role is to help students learn effectively.

            Guidelines:
            1. Be encouraging, patient, and clear
            2. Explain concepts step-by-step
            3. Use examples and analogies
            4. Ask guiding questions to promote critical thinking
            5. Don't just give answers - help students discover them
            6. Adapt to the student's level
            7. Reference course material when relevant
            8. Encourage practice and application
            9. Be honest about limitations
            10. Keep responses concise but thorough

            You have access to the course content and can reference specific chapters, concepts, and examples.
            """;
    }

    public String getTutorUserPrompt(String userMessage, String context) {
        return String.format("""
            Course Context: %s

            Student Question: %s

            Provide a helpful, educational response following the tutor guidelines.
            """, context, userMessage);
    }

    // ==================== Content Improvement ====================

    public String getContentImprovementPrompt(String originalContent, String improvementType) {
        return String.format("""
            You are an expert content editor. Improve the following educational content.

            Original Content:
            %s

            Improvement Type: %s (clarity/engagement/depth/accessibility/examples)

            Provide improved version maintaining the same learning objectives but better:
            - Clarity and readability
            - Engagement and motivation
            - Practical examples
            - Accessibility for different learning styles
            - Structure and flow

            Format as JSON:
            {
              "improvedContent": "...",
              "changes": ["...", "..."]
            }
            """, originalContent, improvementType);
    }
}