package com.pathfinder.entity;

import com.pathfinder.domain.ProjectStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name="user_projects", uniqueConstraints=@UniqueConstraint(name="uk_user_stage_project",columnNames={"user_id","stage_id"}))
@Getter @Setter @NoArgsConstructor
public class UserProject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount user;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="stage_id",nullable=false) private RoadmapStage stage;
    @Column(length=500) private String githubUrl;
    @Column(length=500) private String demoUrl;
    @Column(columnDefinition="TEXT") private String notes;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private ProjectStatus status=ProjectStatus.NOT_STARTED;
    @Column(nullable=false) private int score;
    @Column(nullable=false) private Instant updatedAt=Instant.now();
    @PreUpdate void touch(){updatedAt=Instant.now();}
}
