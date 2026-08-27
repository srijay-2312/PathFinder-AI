package com.pathfinder.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "learning_roadmaps", indexes = @Index(name = "idx_roadmap_user_active", columnList = "user_id,active"))
@Getter @Setter @NoArgsConstructor
public class LearningRoadmap {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;
    @Column(nullable = false, length = 160) private String careerGoal;
    @Column(columnDefinition = "TEXT") private String summary;
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    @OneToMany(mappedBy = "roadmap", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<RoadmapStage> stages = new ArrayList<>();
    public void addStage(RoadmapStage stage) { stages.add(stage); stage.setRoadmap(this); }
}
