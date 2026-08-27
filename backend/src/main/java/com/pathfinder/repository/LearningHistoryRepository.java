package com.pathfinder.repository;

import com.pathfinder.entity.LearningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LearningHistoryRepository extends JpaRepository<LearningHistory, Long> {
    List<LearningHistory> findTop30ByUserIdOrderByCreatedAtDesc(Long userId);
}
