package com.pathfinder.repository;

import com.pathfinder.entity.RoadmapStage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoadmapStageRepository extends JpaRepository<RoadmapStage, Long> {
    Optional<RoadmapStage> findByIdAndRoadmapUserId(Long id, Long userId);
}
