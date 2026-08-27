package com.pathfinder.service;

import com.pathfinder.domain.HistoryType;
import com.pathfinder.dto.ProfileDtos.OnboardingRequest;
import com.pathfinder.dto.ProfileDtos.ProfileView;
import com.pathfinder.entity.LearnerProfile;
import com.pathfinder.exception.ApiException;
import com.pathfinder.repository.LearnerProfileRepository;
import com.pathfinder.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class ProfileService {
    private final LearnerProfileRepository profiles; private final UserRepository users; private final CurrentUserService current; private final HistoryService history;
    public ProfileService(LearnerProfileRepository profiles, UserRepository users, CurrentUserService current, HistoryService history) { this.profiles=profiles; this.users=users; this.current=current; this.history=history; }
    @Transactional public ProfileView save(OnboardingRequest request) {
        var user = current.require();
        LearnerProfile profile = profiles.findByUserId(user.getId()).orElseGet(LearnerProfile::new); profile.setUser(user);
        profile.setEducationOrRole(request.educationOrRole()); profile.setCareerGoal(request.careerGoal()); profile.setTargetSkill(request.targetSkill());
        profile.setExperienceLevel(request.experienceLevel()); profile.setKnownSkills(join(request.knownSkills())); profile.setInterests(join(request.interests()));
        profile.setCompletedCourses(join(request.completedCourses())); profile.setLearningObjectives(join(request.learningObjectives()));
        profile.setNaturalLanguageGoal(request.naturalLanguageGoal()==null?request.careerGoal():request.naturalLanguageGoal().trim());
        profile.setLearningStyle(request.learningStyle()); profile.setWeeklyHours(request.weeklyHours());
        profile.setPreferredPace(request.preferredPace()); profile.setTargetTimeline(request.targetTimeline()); profiles.save(profile);
        user.setOnboardingComplete(true); users.save(user); history.record(user, HistoryType.ONBOARDING_COMPLETED, "Completed learner profile for " + request.careerGoal());
        return view(profile);
    }
    public ProfileView get() { var user=current.require(); return view(profiles.findByUserId(user.getId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complete onboarding first."))); }
    public LearnerProfile requireEntity(Long userId) { return profiles.findByUserId(userId).orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Complete onboarding before generating a roadmap.")); }
    public ProfileView view(LearnerProfile p) { return new ProfileView(p.getId(),p.getEducationOrRole(),p.getCareerGoal(),p.getTargetSkill(),p.getExperienceLevel(),split(p.getKnownSkills()),split(p.getInterests()),split(p.getCompletedCourses()),split(p.getLearningObjectives()),p.getLearningStyle(),p.getWeeklyHours(),p.getPreferredPace(),p.getTargetTimeline(),p.getNaturalLanguageGoal()); }
    private String join(List<String> values) { return values==null ? "" : values.stream().map(String::trim).filter(s->!s.isBlank()).distinct().reduce((a,b)->a+"\n"+b).orElse(""); }
    private List<String> split(String value) { return value==null || value.isBlank() ? List.of() : Arrays.stream(value.split("\\n")).toList(); }
}
