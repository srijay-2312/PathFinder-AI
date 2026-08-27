package com.pathfinder.ai;

import com.pathfinder.dto.RoadmapDtos.GeneratedRoadmap;
import com.pathfinder.dto.RoadmapDtos.GeneratedLesson;
import com.pathfinder.dto.RoadmapDtos.GeneratedStage;
import com.pathfinder.entity.LearnerProfile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class FallbackRoadmapFactory {
    public GeneratedRoadmap create(LearnerProfile profile) {
        String goal = profile.getCareerGoal(); String key = goal.toLowerCase(Locale.ROOT);
        List<String> skills = key.contains("cyber") ? List.of("Networking Fundamentals","Linux Essentials","Security Fundamentals","Python for Security","Web Security","SIEM & Incident Response","Security Portfolio")
                : key.contains("machine") || key.contains("ai engineer") ? List.of("Python","Data Analysis","Statistics","Machine Learning","Deep Learning","Model Deployment","ML Portfolio")
                : key.contains("data analyst") ? List.of("Excel & Data Literacy","SQL","Python","Data Cleaning","Data Visualization","Statistics","Analytics Portfolio")
                : key.contains("frontend") ? List.of("HTML","CSS","JavaScript","React","Testing","Accessibility","Deployment")
                : key.contains("java") || key.contains("full stack") ? List.of("HTML","CSS","JavaScript","React","Java","Spring Boot","MySQL","REST APIs","Authentication","Deployment")
                : List.of("Foundations","Core Concepts","Guided Practice","Applied Project","Intermediate Skills","Capstone","Portfolio & Interview Readiness");
        List<GeneratedStage> stages = new ArrayList<>();
        for (int i=0;i<skills.size();i++) {
            String skill=skills.get(i); String prerequisite=i==0?"your current experience":skills.get(i-1);
            var objectives=List.of("Explain the core concepts","Apply the skill in guided practice","Create evidence of learning");
            var lessons=List.of(
                    new GeneratedLesson("Core concepts","Understand the vocabulary, mental model, and purpose of "+skill+".","Explain a small "+skill+" example step by step.","Create a concept map and one working example."),
                    new GeneratedLesson("Guided application","Follow a complete workflow and identify why each decision is made.","Rebuild the guided example with one changed requirement.","Complete a guided exercise and document mistakes."),
                    new GeneratedLesson("Independent evidence","Combine the concepts in a result that can be reviewed.","Build a small outcome without copying the guided solution.","Submit a mini project and explain your decisions."));
            stages.add(new GeneratedStage(i+1,skill,"Build practical confidence in "+skill+".",skill+" follows "+prerequisite+" and moves you toward "+goal+".",i<4?12:18,i<3?"Beginner":"Intermediate",objectives,lessons,"Build a focused "+skill+" mini project",skill+" verified"));
        }
        return new GeneratedRoadmap(goal,"A prerequisite-aware journey designed around your current level, available time, and target role.",stages);
    }
}
