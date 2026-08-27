package com.pathfinder.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name="assessment_attempts",indexes=@Index(name="idx_attempt_user_stage",columnList="user_id,stage_id"))
@Getter @Setter @NoArgsConstructor
public class AssessmentAttempt {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount user;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="stage_id",nullable=false) private RoadmapStage stage;
    @Column(nullable=false) private int score;
    @Column(columnDefinition="TEXT") private String answersJson;
    @Column(nullable=false,updatable=false) private Instant attemptedAt=Instant.now();
}
