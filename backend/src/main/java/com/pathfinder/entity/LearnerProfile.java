package com.pathfinder.entity;

import com.pathfinder.domain.ExperienceLevel;
import com.pathfinder.domain.LearningStyle;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "learner_profiles")
@Getter @Setter @NoArgsConstructor
public class LearnerProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserAccount user;
    @Column(length = 120) private String educationOrRole;
    @Column(nullable = false, length = 160) private String careerGoal;
    @Column(length = 120) private String targetSkill;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private ExperienceLevel experienceLevel;
    @Column(columnDefinition = "TEXT") private String knownSkills;
    @Column(columnDefinition = "TEXT") private String interests;
    @Column(columnDefinition = "TEXT") private String completedCourses;
    @Column(columnDefinition = "TEXT") private String learningObjectives;
    @Column(columnDefinition = "TEXT") private String naturalLanguageGoal;
    @Enumerated(EnumType.STRING) @Column(length = 30) private LearningStyle learningStyle;
    @Column(nullable = false) private int weeklyHours;
    @Column(length = 30) private String preferredPace;
    @Column(length = 80) private String targetTimeline;
    @Column(nullable = false) private Instant updatedAt = Instant.now();
    @PreUpdate void touch() { updatedAt = Instant.now(); }
}
