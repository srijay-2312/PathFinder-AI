package com.pathfinder.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pathfinder.config.AppProperties;
import com.pathfinder.dto.RoadmapDtos.GeneratedRoadmap;
import com.pathfinder.entity.LearnerProfile;
import com.pathfinder.entity.LearningRoadmap;
import com.pathfinder.entity.RoadmapStage;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GroqAiService implements AiService {
    private final AppProperties properties; private final ObjectMapper mapper; private final FallbackRoadmapFactory fallback;
    public GroqAiService(AppProperties properties, ObjectMapper mapper, FallbackRoadmapFactory fallback) { this.properties=properties; this.mapper=mapper; this.fallback=fallback; }

    @Override public GeneratedRoadmap generateRoadmap(LearnerProfile profile) {
        if (!configured()) return fallback.create(profile);
        String system = "You are PathFinder AI. Return only valid JSON with keys careerGoal, summary, stages. Each stage must contain order, skill, description, reason, estimatedHours, difficulty, learningObjectives (array), lessons (array of objects with title, explanation, example, practiceTask), projectIdea, milestone. Create 6-10 ordered, prerequisite-aware stages. Give 3-5 substantive lessons per stage. Never suggest simultaneous unrelated skills.";
        String user = "Natural-language goal: "+profile.getNaturalLanguageGoal()+"\nCareer goal: "+profile.getCareerGoal()+"\nTarget skill: "+profile.getTargetSkill()+"\nObjectives: "+profile.getLearningObjectives()+"\nLevel: "+profile.getExperienceLevel()+"\nKnown skills: "+profile.getKnownSkills()+"\nCompleted courses: "+profile.getCompletedCourses()+"\nInterests: "+profile.getInterests()+"\nWeekly hours: "+profile.getWeeklyHours()+"\nLearning style: "+profile.getLearningStyle()+"\nPreferred pace: "+profile.getPreferredPace()+"\nTimeline: "+profile.getTargetTimeline();
        try {
            String first=completion(system,user,true);
            try { return mapper.readValue(cleanJson(first), GeneratedRoadmap.class); }
            catch (Exception invalid) {
                String repaired=completion("Return only valid JSON matching this exact shape: {careerGoal:string,summary:string,stages:[{order:number,skill:string,description:string,reason:string,estimatedHours:number,difficulty:string,learningObjectives:string[],lessons:[{title:string,explanation:string,example:string,practiceTask:string}],projectIdea:string,milestone:string}]}. Do not add markdown.",first,true);
                return mapper.readValue(cleanJson(repaired), GeneratedRoadmap.class);
            }
        } catch (Exception ignored) { return fallback.create(profile); }
    }
    @Override public AiAnswer answer(String question, LearnerProfile profile, LearningRoadmap roadmap) {
        RoadmapStage stage = roadmap.getStages().stream().filter(s -> s.getState().name().equals("AVAILABLE") || s.getState().name().equals("IN_PROGRESS") || s.getState().name().equals("NEEDS_REVIEW")).findFirst().orElse(null);
        String current = stage==null?"roadmap complete":stage.getSkillName();
        if (!configured()) return new AiAnswer("Your current focus is "+current+" because it is the earliest incomplete prerequisite for "+profile.getCareerGoal()+". Complete its learning modules, practice, project, and skill quiz before the next skill unlocks.", true);
        try {
            String system="You are PathFinder AI, a concise and supportive learning coach. Use only the provided learner and roadmap context. Explain why a recommendation fits the learner, identify the next useful action, respect prerequisites, and never claim progress that was not recorded. Adapt wording and practice suggestions to the learner's feedback.";
            String evidence=stage==null?"No active stage":("Content "+stage.getContentProgress()+"%, practice "+stage.getPracticeProgress()+"%, project "+stage.getProjectScore()+"%, assessment "+stage.getAssessmentScore()+"%, mastery "+stage.getCompletionScore()+"%");
            String feedback=stage==null?"None":("Difficulty "+stage.getDifficultyFeedback()+", relevance "+stage.getRelevanceFeedback()+", requested action "+stage.getRequestedAction()+", notes "+stage.getFeedbackNotes());
            String user="Natural-language goal: "+profile.getNaturalLanguageGoal()+"\nCareer goal: "+profile.getCareerGoal()+"\nObjectives: "+profile.getLearningObjectives()+"\nExperience: "+profile.getExperienceLevel()+"\nKnown skills: "+profile.getKnownSkills()+"\nCompleted courses: "+profile.getCompletedCourses()+"\nInterests: "+profile.getInterests()+"\nLearning style: "+profile.getLearningStyle()+"\nPace and schedule: "+profile.getPreferredPace()+", "+profile.getWeeklyHours()+" hours/week\nCurrent skill: "+current+"\nCurrent evidence: "+evidence+"\nLearner feedback: "+feedback+"\nQuestion: "+question;
            return new AiAnswer(completion(system,user,false), false);
        } catch (Exception ignored) { return new AiAnswer("Focus on "+current+" now. It is the next required dependency for "+profile.getCareerGoal()+". I could not reach Groq, so this explanation was generated from your saved roadmap.", true); }
    }
    @Override public GoalInterpretation interpretGoal(String message) {
        if (!configured()) return fallbackGoal(message);
        try {
            String system="You are a learning-goal discovery coach. Interpret the learner's natural language. Return only JSON with reply, careerGoal, objectives (array), interests (array). Ask a helpful clarification inside reply when the goal is broad, but still provide useful suggestions.";
            JsonNode node=mapper.readTree(cleanJson(completion(system,message,true)));
            List<String> objectives=new java.util.ArrayList<>(); node.path("objectives").forEach(item->objectives.add(item.asText()));
            List<String> interests=new java.util.ArrayList<>(); node.path("interests").forEach(item->interests.add(item.asText()));
            return new GoalInterpretation(node.path("reply").asText("I translated your goal into a focused learning direction."),node.path("careerGoal").asText(message),objectives,interests,false);
        } catch (Exception ignored) { return fallbackGoal(message); }
    }
    private GoalInterpretation fallbackGoal(String message) {
        String goal=message==null||message.isBlank()?"Build practical technology skills":message.trim();
        return new GoalInterpretation("I understood your goal. I will turn it into a prerequisite-aware path and keep each recommendation tied to measurable evidence.",goal,List.of("Understand the foundations","Apply skills through guided practice","Build a portfolio-ready project"),List.of("Practical learning","Project-based learning"),true);
    }
    private boolean configured() { return properties.ai()!=null && properties.ai().groqApiKey()!=null && !properties.ai().groqApiKey().isBlank(); }
    private String completion(String system, String user, boolean jsonMode) throws Exception {
        RestClient client=RestClient.builder().baseUrl(properties.ai().groqBaseUrl()).defaultHeader("Authorization","Bearer "+properties.ai().groqApiKey()).build();
        Map<String,Object> body=new java.util.LinkedHashMap<>(); body.put("model",properties.ai().groqModel()); body.put("temperature",0.2);
        body.put("messages",List.of(Map.of("role","system","content",system),Map.of("role","user","content",user)));
        if(jsonMode) body.put("response_format",Map.of("type","json_object"));
        String raw=client.post().uri("/chat/completions").contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class);
        JsonNode root=mapper.readTree(raw); return root.path("choices").path(0).path("message").path("content").asText();
    }
    private String cleanJson(String value){String clean=value==null?"":value.trim();if(clean.startsWith("```")){int firstNewline=clean.indexOf('\n');int lastFence=clean.lastIndexOf("```");if(firstNewline>=0&&lastFence>firstNewline)clean=clean.substring(firstNewline+1,lastFence).trim();}return clean;}
}
