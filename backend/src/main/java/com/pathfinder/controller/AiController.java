package com.pathfinder.controller;

import com.pathfinder.dto.RoadmapDtos.ChatRequest;
import com.pathfinder.dto.RoadmapDtos.ChatResponse;
import com.pathfinder.dto.RoadmapDtos.GoalChatRequest;
import com.pathfinder.dto.RoadmapDtos.GoalChatResponse;
import com.pathfinder.exception.ApiException;
import com.pathfinder.service.AiAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/ai")
public class AiController {
    private final AiAssistantService assistant; public AiController(AiAssistantService assistant){this.assistant=assistant;}
    @PostMapping("/chat") public ChatResponse chat(@RequestBody ChatRequest request){if(request.message()==null||request.message().isBlank())throw new ApiException(HttpStatus.BAD_REQUEST,"Ask a question first.");return assistant.answer(request.message());}
    @PostMapping("/onboarding/chat") public GoalChatResponse onboardingChat(@RequestBody GoalChatRequest request){if(request.message()==null||request.message().isBlank())throw new ApiException(HttpStatus.BAD_REQUEST,"Describe your goal first.");return assistant.interpretGoal(request.message());}
}
