package com.pathfinder.repository;

import com.pathfinder.entity.LearningRoadmap;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, Long> {
    @EntityGraph(attributePaths = "stages")
    Optional<LearningRoadmap> findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
}
