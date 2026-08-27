package com.pathfinder.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pathfinder.ai.AiService;
import com.pathfinder.config.AppProperties;
import com.pathfinder.domain.HistoryType;
import com.pathfinder.domain.StageState;
import com.pathfinder.dto.RoadmapDtos.*;
import com.pathfinder.entity.LearningRoadmap;
import com.pathfinder.entity.RoadmapStage;
import com.pathfinder.exception.ApiException;
import com.pathfinder.repository.LearningRoadmapRepository;
import com.pathfinder.repository.RoadmapStageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class RoadmapService {
    private final LearningRoadmapRepository roadmaps; private final RoadmapStageRepository stages; private final CurrentUserService current;
    private final ProfileService profiles; private final AiService ai; private final HistoryService history; private final AppProperties properties;
    private final ObjectMapper mapper; private final LearningContentFactory content;
    public RoadmapService(LearningRoadmapRepository roadmaps, RoadmapStageRepository stages, CurrentUserService current,
                          ProfileService profiles, AiService ai, HistoryService history, AppProperties properties,
                          ObjectMapper mapper, LearningContentFactory content) {
        this.roadmaps=roadmaps; this.stages=stages; this.current=current; this.profiles=profiles; this.ai=ai; this.history=history; this.properties=properties;
        this.mapper=mapper; this.content=content;
    }
    @Transactional public RoadmapView generate() {
        var user=current.require(); var profile=profiles.requireEntity(user.getId());
        Set<String> preserved=new HashSet<>();
        roadmaps.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId()).ifPresent(old -> {
            old.getStages().stream().filter(s->s.getState()==StageState.COMPLETED || s.getState()==StageState.PREVIOUSLY_KNOWN).map(s->normalize(s.getSkillName())).forEach(preserved::add);
            old.setActive(false); roadmaps.save(old);
        });
        Set<String> known=new HashSet<>(preserved); split(profile.getKnownSkills()).stream().map(this::normalize).forEach(known::add);
        split(profile.getCompletedCourses()).stream().map(this::normalize).forEach(known::add);
        GeneratedRoadmap generated=ai.generateRoadmap(profile);
        if (generated.stages()==null || generated.stages().size()<3) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,"A valid roadmap could not be generated. Please try again.");
        LearningRoadmap roadmap=new LearningRoadmap(); roadmap.setUser(user); roadmap.setCareerGoal(profile.getCareerGoal()); roadmap.setSummary(generated.summary());
        boolean availableAssigned=false;
        List<GeneratedStage> ordered=generated.stages().stream()
                .filter(s->s!=null&&s.skill()!=null&&!s.skill().isBlank())
                .sorted(Comparator.comparingInt(GeneratedStage::order))
                .collect(java.util.stream.Collectors.toMap(s->normalize(s.skill()),s->s,(first,duplicate)->first,LinkedHashMap::new))
                .values().stream().toList();
        if(ordered.size()<3) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,"The generated path did not contain enough valid stages.");
        for (int i=0;i<ordered.size();i++) {
            GeneratedStage item=ordered.get(i); RoadmapStage stage=new RoadmapStage(); stage.setOrderIndex(i+1); stage.setSkillName(item.skill()); stage.setDescription(item.description());
            stage.setReason(item.reason()); stage.setEstimatedHours(Math.max(1,item.estimatedHours())); stage.setDifficulty(item.difficulty());
            stage.setLearningObjectives(item.learningObjectives()==null?"":String.join("\n",item.learningObjectives())); stage.setProjectIdea(item.projectIdea()); stage.setMilestone(item.milestone());
            var lessonViews=content.lessons(item.skill(),item.learningObjectives(),item.lessons());
            stage.setLessonContent(json(lessonViews)); stage.setLearningResources(json(content.resources(item.skill())));
            if (known.contains(normalize(item.skill()))) { stage.setState(StageState.PREVIOUSLY_KNOWN); stage.setCompletionScore(100); stage.setContentProgress(100); stage.setPracticeProgress(100); stage.setProjectScore(100); stage.setAssessmentScore(100); stage.setCompletedAt(Instant.now()); }
            else if (!availableAssigned) { stage.setState(StageState.AVAILABLE); availableAssigned=true; }
            else stage.setState(StageState.LOCKED);
            roadmap.addStage(stage);
        }
        roadmaps.save(roadmap); history.record(user, HistoryType.ROADMAP_CREATED,"Created a learning roadmap for "+profile.getCareerGoal());
        return view(roadmap);
    }
    @Transactional(readOnly=true) public RoadmapView current() { return view(requireCurrent(current.require().getId())); }
    @Transactional public ProgressResult update(Long stageId, ProgressRequest request) {
        var user=current.require(); RoadmapStage stage=stages.findByIdAndRoadmapUserId(stageId,user.getId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Roadmap stage not found."));
        if (stage.getState()==StageState.LOCKED) throw new ApiException(HttpStatus.CONFLICT,"Complete the current prerequisite before updating this skill.");
        if (stage.getState()==StageState.PREVIOUSLY_KNOWN || stage.getState()==StageState.COMPLETED) throw new ApiException(HttpStatus.CONFLICT,"This skill is already complete.");
        stage.setContentProgress(request.contentProgress()); stage.setPracticeProgress(request.practiceProgress()); stage.setProjectScore(request.projectScore()); stage.setAssessmentScore(request.assessmentScore());
        int score=CompletionPolicy.score(request.contentProgress(),request.practiceProgress(),request.projectScore(),request.assessmentScore()); stage.setCompletionScore(score); stage.setStartedAt(stage.getStartedAt()==null?Instant.now():stage.getStartedAt());
        RoadmapStage unlocked=null; String explanation;
        if (score>=properties.completionThreshold()) {
            stage.setState(StageState.COMPLETED); stage.setCompletedAt(Instant.now()); history.record(user,HistoryType.SKILL_COMPLETED,"Completed "+stage.getSkillName()+" with a mastery score of "+score+"%");
            LearningRoadmap roadmap=requireCurrent(user.getId());
            unlocked=roadmap.getStages().stream().filter(s->s.getOrderIndex()>stage.getOrderIndex() && s.getState()==StageState.LOCKED).min(Comparator.comparingInt(RoadmapStage::getOrderIndex)).orElse(null);
            if (unlocked!=null) { unlocked.setState(StageState.AVAILABLE); stages.save(unlocked); history.record(user,HistoryType.SKILL_UNLOCKED,"Unlocked "+unlocked.getSkillName()+" after completing "+stage.getSkillName()); }
            explanation=unlocked==null?"You completed the final required skill in this roadmap.":unlocked.getSkillName()+" is now available because "+stage.getSkillName()+" is verified and its prerequisite chain is complete.";
        } else {
            stage.setState(request.assessmentScore()>0 ? StageState.NEEDS_REVIEW : StageState.IN_PROGRESS);
            explanation="Your mastery score is "+score+"%. Reach "+properties.completionThreshold()+"% before the next skill unlocks. Review weaker activities and try again.";
            if (stage.getState()==StageState.NEEDS_REVIEW) history.record(user,HistoryType.NEEDS_REVIEW,stage.getSkillName()+" needs review before progression");
        }
        stages.save(stage); return new ProgressResult(stageView(stage),unlocked==null?null:stageView(unlocked),explanation);
    }
    @Transactional public FeedbackResponse feedback(Long stageId, FeedbackRequest request) {
        var user=current.require(); RoadmapStage stage=stages.findByIdAndRoadmapUserId(stageId,user.getId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Roadmap stage not found."));
        if(stage.getState()==StageState.LOCKED) throw new ApiException(HttpStatus.CONFLICT,"Feedback is available after this prerequisite unlocks.");
        String difficulty=cleanChoice(request.difficulty(),Set.of("TOO_EASY","JUST_RIGHT","TOO_HARD"),"JUST_RIGHT");
        String relevance=cleanChoice(request.relevance(),Set.of("RELEVANT","PARTLY_RELEVANT","NOT_RELEVANT"),"RELEVANT");
        String action=cleanChoice(request.requestedAction(),Set.of("MORE_PRACTICE","EXPLAIN_DIFFERENTLY","CHANGE_RESOURCE","KEEP_PATH"),"KEEP_PATH");
        stage.setDifficultyFeedback(difficulty); stage.setRelevanceFeedback(relevance); stage.setRequestedAction(action); stage.setFeedbackNotes(request.notes()==null?"":request.notes().trim());
        String message;
        if("TOO_HARD".equals(difficulty)){stage.setEstimatedHours(stage.getEstimatedHours()+2);message="The course pace was reduced and extra study time was added.";}
        else if("TOO_EASY".equals(difficulty)){stage.setEstimatedHours(Math.max(1,stage.getEstimatedHours()-1));message="The course pace was increased while keeping prerequisite checks active.";}
        else message="Your current pace was preserved.";
        if("MORE_PRACTICE".equals(action)){stage.setMilestone("Complete extra guided practice before the assessment");message+=" An additional practice recommendation is now active.";}
        else if("EXPLAIN_DIFFERENTLY".equals(action)){stage.setReason((stage.getReason()==null?"":stage.getReason())+" The explanation style was adapted after learner feedback.");message+=" Future guidance will use a different explanation style.";}
        else if("CHANGE_RESOURCE".equals(action)){var resources=parseResources(stage);Collections.reverse(resources);stage.setLearningResources(json(resources));message+=" The resource priority was changed.";}
        if("NOT_RELEVANT".equals(relevance)){stage.setReason((stage.getReason()==null?"":stage.getReason())+" Relevance feedback was recorded for the next roadmap refresh.");message+=" This relevance signal will influence the next generated path.";}
        stages.save(stage); history.record(user,HistoryType.FEEDBACK_RECORDED,"Adapted "+stage.getSkillName()+" from learner feedback");
        return new FeedbackResponse(message,stageView(stage));
    }
    @Transactional(readOnly=true) public LearningRoadmap requireCurrent(Long userId) { return roadmaps.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"No roadmap yet. Complete onboarding and generate your path.")); }
    public RoadmapView view(LearningRoadmap roadmap) {
        long completed=roadmap.getStages().stream().filter(s->s.getState()==StageState.COMPLETED || s.getState()==StageState.PREVIOUSLY_KNOWN).count();
        int progress=roadmap.getStages().isEmpty()?0:(int)Math.round(completed*100.0/roadmap.getStages().size());
        return new RoadmapView(roadmap.getId(),roadmap.getCareerGoal(),roadmap.getSummary(),progress,roadmap.getStages().stream().sorted(Comparator.comparingInt(RoadmapStage::getOrderIndex)).map(this::stageView).toList());
    }
    private StageView stageView(RoadmapStage s) { return new StageView(s.getId(),s.getOrderIndex(),s.getSkillName(),s.getDescription(),s.getReason(),split(s.getLearningObjectives()),parseLessons(s),parseResources(s),s.getProjectIdea(),s.getMilestone(),s.getState(),s.getEstimatedHours(),s.getDifficulty(),s.getContentProgress(),s.getPracticeProgress(),s.getProjectScore(),s.getAssessmentScore(),s.getCompletionScore()); }
    private List<LessonView> parseLessons(RoadmapStage stage) { try { if(stage.getLessonContent()!=null&&!stage.getLessonContent().isBlank())return mapper.readValue(stage.getLessonContent(),new TypeReference<>(){}); } catch(Exception ignored){} return content.lessons(stage.getSkillName(),split(stage.getLearningObjectives()),List.of()); }
    private List<ResourceView> parseResources(RoadmapStage stage) { try { if(stage.getLearningResources()!=null&&!stage.getLearningResources().isBlank())return new ArrayList<>(mapper.readValue(stage.getLearningResources(),new TypeReference<List<ResourceView>>(){})); } catch(Exception ignored){} return new ArrayList<>(content.resources(stage.getSkillName())); }
    private String json(Object value) { try { return mapper.writeValueAsString(value); } catch(Exception ignored) { return "[]"; } }
    private String cleanChoice(String value, Set<String> allowed, String fallback) { String clean=value==null?"":value.trim().toUpperCase(Locale.ROOT); return allowed.contains(clean)?clean:fallback; }
    private List<String> split(String value) { return value==null||value.isBlank()?List.of():Arrays.stream(value.split("\\n")).toList(); }
    private String normalize(String value) { return value==null?"":value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]",""); }
}
