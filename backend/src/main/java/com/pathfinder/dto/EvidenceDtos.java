package com.pathfinder.dto;

import com.pathfinder.domain.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class EvidenceDtos {
    private EvidenceDtos(){}
    public record ProjectRequest(@Size(max=500) String githubUrl,@Size(max=500) String demoUrl,@Size(max=4000) String notes,@NotNull ProjectStatus status){}
    public record ProjectView(Long id,Long stageId,String skillName,String projectIdea,String githubUrl,String demoUrl,String notes,ProjectStatus status,int score){}
    public record QuestionView(int id,String prompt,List<String> options){}
    public record AssessmentView(Long stageId,String skillName,List<QuestionView> questions,List<AttemptView> recentAttempts){}
    public record AssessmentSubmit(List<Integer> answers){}
    public record AttemptView(int score,Instant attemptedAt){}
}
