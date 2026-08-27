package com.pathfinder.dto;

import com.pathfinder.domain.StageState;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public final class RoadmapDtos {
    private RoadmapDtos() {}
    public record LessonView(String title, String explanation, String example, String practiceTask) {}
    public record ResourceView(String title, String type, String url, String provider) {}
    public record GeneratedLesson(String title, String explanation, String example, String practiceTask) {}
    public record GeneratedStage(int order, String skill, String description, String reason, int estimatedHours,
                                 String difficulty, List<String> learningObjectives, List<GeneratedLesson> lessons,
                                 String projectIdea, String milestone) {}
    public record GeneratedRoadmap(String careerGoal, String summary, List<GeneratedStage> stages) {}
    public record RoadmapView(Long id, String careerGoal, String summary, int completionPercentage, List<StageView> stages) {}
    public record StageView(Long id, int order, String skillName, String description, String reason,
                            List<String> learningObjectives, List<LessonView> lessons, List<ResourceView> resources,
                            String projectIdea, String milestone,
                            StageState state, int estimatedHours, String difficulty, int contentProgress,
                            int practiceProgress, int projectScore, int assessmentScore, int completionScore) {}
    public record ProgressRequest(@NotNull @Min(0) @Max(100) Integer contentProgress,
                                  @NotNull @Min(0) @Max(100) Integer practiceProgress,
                                  @NotNull @Min(0) @Max(100) Integer projectScore,
                                  @NotNull @Min(0) @Max(100) Integer assessmentScore) {}
    public record ProgressResult(StageView stage, StageView unlockedStage, String explanation) {}
    public record HistoryView(String type, String message, Instant createdAt) {}
    public record ChatRequest(String message) {}
    public record ChatResponse(String answer, boolean fallbackUsed) {}
    public record GoalChatRequest(String message) {}
    public record GoalChatResponse(String reply, String suggestedCareerGoal, List<String> suggestedObjectives,
                                   List<String> suggestedInterests, boolean fallbackUsed) {}
    public record FeedbackRequest(String difficulty, String relevance, String requestedAction, String notes) {}
    public record FeedbackResponse(String message, StageView adaptedStage) {}
}
