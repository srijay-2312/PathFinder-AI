package com.pathfinder.controller;

import com.pathfinder.dto.ProfileDtos.*;
import com.pathfinder.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class ProfileController {
    private final ProfileService profiles; public ProfileController(ProfileService profiles){this.profiles=profiles;}
    @PostMapping("/onboarding") public ProfileView onboarding(@Valid @RequestBody OnboardingRequest request){return profiles.save(request);}
    @GetMapping("/profile") public ProfileView profile(){return profiles.get();}
    @PutMapping("/profile") public ProfileView update(@Valid @RequestBody OnboardingRequest request){return profiles.save(request);}
}
