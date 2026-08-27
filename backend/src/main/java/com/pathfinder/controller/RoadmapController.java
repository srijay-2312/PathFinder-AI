package com.pathfinder.controller;

import com.pathfinder.dto.RoadmapDtos.*;
import com.pathfinder.service.CurrentUserService;
import com.pathfinder.service.HistoryService;
import com.pathfinder.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController @RequestMapping("/api")
public class RoadmapController {
    private final RoadmapService roadmaps; private final CurrentUserService current; private final HistoryService history;
    public RoadmapController(RoadmapService roadmaps,CurrentUserService current,HistoryService history){this.roadmaps=roadmaps;this.current=current;this.history=history;}
    @PostMapping("/ai/generate-roadmap") public RoadmapView generate(){return roadmaps.generate();}
    @GetMapping("/roadmaps/current") public RoadmapView current(){return roadmaps.current();}
    @PutMapping("/skills/{id}/progress") public ProgressResult progress(@PathVariable Long id,@Valid @RequestBody ProgressRequest request){return roadmaps.update(id,request);}
    @PutMapping("/skills/{id}/feedback") public FeedbackResponse feedback(@PathVariable Long id,@RequestBody FeedbackRequest request){return roadmaps.feedback(id,request);}
    @GetMapping("/history") public List<HistoryView> history(){return history.list(current.require().getId());}
}
