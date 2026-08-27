package com.pathfinder.controller;

import com.pathfinder.dto.EvidenceDtos.*;
import com.pathfinder.service.EvidenceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class EvidenceController {
    private final EvidenceService evidence; public EvidenceController(EvidenceService evidence){this.evidence=evidence;}
    @GetMapping("/projects/current") public ProjectView project(){return evidence.project();}
    @PutMapping("/projects/current") public ProjectView saveProject(@Valid @RequestBody ProjectRequest request){return evidence.saveProject(request);}
    @GetMapping("/assessments/current") public AssessmentView assessment(){return evidence.assessment();}
    @PostMapping("/assessments/current/submit") public AttemptView submit(@RequestBody AssessmentSubmit request){return evidence.submit(request);}
}
