package com.pathfinder.entity;

import com.pathfinder.domain.StageState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "roadmap_stages", uniqueConstraints = @UniqueConstraint(name = "uk_roadmap_stage_order", columnNames = {"roadmap_id", "order_index"}))
@Getter @Setter @NoArgsConstructor
public class RoadmapStage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "roadmap_id", nullable = false)
    private LearningRoadmap roadmap;
    @Column(name = "order_index", nullable = false) private int orderIndex;
    @Column(nullable = false, length = 120) private String skillName;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(columnDefinition = "TEXT") private String reason;
    @Column(columnDefinition = "TEXT") private String learningObjectives;
    @Column(columnDefinition = "LONGTEXT") private String lessonContent;
    @Column(columnDefinition = "LONGTEXT") private String learningResources;
    @Column(length = 220) private String projectIdea;
    @Column(length = 120) private String milestone;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private StageState state;
    @Column(nullable = false) private int estimatedHours;
    @Column(length = 30) private String difficulty;
    @Column(nullable = false) private int contentProgress;
    @Column(nullable = false) private int practiceProgress;
    @Column(nullable = false) private int projectScore;
    @Column(nullable = false) private int assessmentScore;
    @Column(nullable = false) private int completionScore;
    private Instant startedAt;
    private Instant completedAt;
    @Column(length = 30) private String difficultyFeedback;
    @Column(length = 30) private String relevanceFeedback;
    @Column(length = 40) private String requestedAction;
    @Column(length = 1000) private String feedbackNotes;
}
