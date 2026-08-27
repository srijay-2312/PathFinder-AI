package com.pathfinder.repository;

import com.pathfinder.entity.AssessmentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssessmentAttemptRepository extends JpaRepository<AssessmentAttempt,Long>{List<AssessmentAttempt> findTop10ByUserIdAndStageIdOrderByAttemptedAtDesc(Long userId,Long stageId);}
