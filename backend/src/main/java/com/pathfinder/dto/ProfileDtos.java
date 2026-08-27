package com.pathfinder.dto;

import com.pathfinder.domain.ExperienceLevel;
import com.pathfinder.domain.LearningStyle;
import jakarta.validation.constraints.*;
import java.util.List;

public final class ProfileDtos {
    private ProfileDtos() {}
    public record OnboardingRequest(
            @NotBlank @Size(max=120) String educationOrRole,
            @NotBlank @Size(max=160) String careerGoal,
            @Size(max=120) String targetSkill,
            @NotNull ExperienceLevel experienceLevel,
            List<@Size(max=60) String> knownSkills,
            List<@Size(max=60) String> interests,
            List<@Size(max=120) String> completedCourses,
            List<@Size(max=160) String> learningObjectives,
            @NotNull LearningStyle learningStyle,
            @Min(1) @Max(80) int weeklyHours,
            @NotBlank @Size(max=30) String preferredPace,
            @NotBlank @Size(max=80) String targetTimeline,
            @Size(max=2000) String naturalLanguageGoal
    ) {}
    public record ProfileView(Long id, String educationOrRole, String careerGoal, String targetSkill,
                              ExperienceLevel experienceLevel, List<String> knownSkills, List<String> interests,
                              List<String> completedCourses, List<String> learningObjectives,
                              LearningStyle learningStyle, int weeklyHours, String preferredPace,
                              String targetTimeline, String naturalLanguageGoal) {}
}
