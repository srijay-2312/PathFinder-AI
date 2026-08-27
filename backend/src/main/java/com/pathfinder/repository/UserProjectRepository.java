package com.pathfinder.repository;

import com.pathfinder.entity.UserProject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserProjectRepository extends JpaRepository<UserProject,Long>{Optional<UserProject> findByUserIdAndStageId(Long userId,Long stageId);}
