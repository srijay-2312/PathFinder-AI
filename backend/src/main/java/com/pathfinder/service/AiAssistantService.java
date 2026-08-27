package com.pathfinder.service;

import com.pathfinder.ai.AiService;
import com.pathfinder.domain.HistoryType;
import com.pathfinder.dto.RoadmapDtos.ChatResponse;
import com.pathfinder.dto.RoadmapDtos.GoalChatResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiAssistantService {
    private final CurrentUserService current; private final ProfileService profiles; private final RoadmapService roadmaps; private final AiService ai; private final HistoryService history;
    public AiAssistantService(CurrentUserService current, ProfileService profiles, RoadmapService roadmaps, AiService ai, HistoryService history) { this.current=current; this.profiles=profiles; this.roadmaps=roadmaps; this.ai=ai; this.history=history; }
    @Transactional public ChatResponse answer(String question) {
        var user=current.require(); var profile=profiles.requireEntity(user.getId()); var roadmap=roadmaps.requireCurrent(user.getId());
        var answer=ai.answer(question,profile,roadmap); history.record(user, HistoryType.AI_INTERACTION,"Asked the learning assistant about the current path");
        return new ChatResponse(answer.text(),answer.fallbackUsed());
    }
    @Transactional public GoalChatResponse interpretGoal(String message) {
        var user=current.require(); var result=ai.interpretGoal(message);
        history.record(user, HistoryType.GOAL_DISCOVERY,"Used conversational goal discovery");
        return new GoalChatResponse(result.reply(),result.careerGoal(),result.objectives(),result.interests(),result.fallbackUsed());
    }
}
