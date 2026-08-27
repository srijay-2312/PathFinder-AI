package com.pathfinder.entity;

import com.pathfinder.domain.HistoryType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "learning_history", indexes = @Index(name = "idx_history_user_created", columnList = "user_id,created_at"))
@Getter @Setter @NoArgsConstructor
public class LearningHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private UserAccount user;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private HistoryType type;
    @Column(nullable = false, length = 500) private String message;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
}
