package com.pathfinder.ai;

import com.pathfinder.dto.RoadmapDtos.GeneratedRoadmap;
import com.pathfinder.entity.LearnerProfile;
import com.pathfinder.entity.LearningRoadmap;
import java.util.List;

public interface AiService {
    GeneratedRoadmap generateRoadmap(LearnerProfile profile);
    AiAnswer answer(String question, LearnerProfile profile, LearningRoadmap roadmap);
    GoalInterpretation interpretGoal(String message);
    record AiAnswer(String text, boolean fallbackUsed) {}
    record GoalInterpretation(String reply, String careerGoal, List<String> objectives, List<String> interests, boolean fallbackUsed) {}
}
