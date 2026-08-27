package com.pathfinder.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pathfinder.domain.ProjectStatus;
import com.pathfinder.domain.StageState;
import com.pathfinder.dto.EvidenceDtos.*;
import com.pathfinder.dto.RoadmapDtos.ProgressRequest;
import com.pathfinder.entity.AssessmentAttempt;
import com.pathfinder.entity.RoadmapStage;
import com.pathfinder.entity.UserProject;
import com.pathfinder.exception.ApiException;
import com.pathfinder.repository.AssessmentAttemptRepository;
import com.pathfinder.repository.RoadmapStageRepository;
import com.pathfinder.repository.UserProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EvidenceService {
    private final CurrentUserService current; private final RoadmapService roadmaps; private final RoadmapStageRepository stages;
    private final UserProjectRepository projects; private final AssessmentAttemptRepository attempts; private final ObjectMapper mapper;
    private final SkillQuestionBank questionBank;
    public EvidenceService(CurrentUserService current,RoadmapService roadmaps,RoadmapStageRepository stages,UserProjectRepository projects,AssessmentAttemptRepository attempts,ObjectMapper mapper,SkillQuestionBank questionBank){this.current=current;this.roadmaps=roadmaps;this.stages=stages;this.projects=projects;this.attempts=attempts;this.mapper=mapper;this.questionBank=questionBank;}
    @Transactional(readOnly=true) public ProjectView project(){var user=current.require();var stage=active(user.getId());return view(projects.findByUserIdAndStageId(user.getId(),stage.getId()).orElse(null),stage);}
    @Transactional public ProjectView saveProject(ProjectRequest request){var user=current.require();var stage=active(user.getId());var project=projects.findByUserIdAndStageId(user.getId(),stage.getId()).orElseGet(UserProject::new);project.setUser(user);project.setStage(stage);project.setGithubUrl(request.githubUrl());project.setDemoUrl(request.demoUrl());project.setNotes(request.notes());project.setStatus(request.status());int score=switch(request.status()){case NOT_STARTED->0;case IN_PROGRESS->40;case SUBMITTED->75;case COMPLETED->100;};project.setScore(score);projects.save(project);roadmaps.update(stage.getId(),new ProgressRequest(stage.getContentProgress(),stage.getPracticeProgress(),score,stage.getAssessmentScore()));return view(project,stage);}
    @Transactional(readOnly=true) public AssessmentView assessment(){var user=current.require();var stage=active(user.getId());var recent=attempts.findTop10ByUserIdAndStageIdOrderByAttemptedAtDesc(user.getId(),stage.getId()).stream().map(a->new AttemptView(a.getScore(),a.getAttemptedAt())).toList();return new AssessmentView(stage.getId(),stage.getSkillName(),questions(stage),recent);}
    @Transactional public AttemptView submit(AssessmentSubmit request){var user=current.require();var stage=active(user.getId());var questions=questionBank.questions(stage.getSkillName());if(request.answers()==null||request.answers().size()!=questions.size())throw new ApiException(HttpStatus.BAD_REQUEST,"Answer all quiz questions.");int matches=0;for(int i=0;i<questions.size();i++)if(request.answers().get(i)!=null&&request.answers().get(i)==questions.get(i).correctIndex())matches++;int score=(int)Math.round(matches*100.0/questions.size());AssessmentAttempt attempt=new AssessmentAttempt();attempt.setUser(user);attempt.setStage(stage);attempt.setScore(score);try{attempt.setAnswersJson(mapper.writeValueAsString(request.answers()));}catch(Exception ignored){attempt.setAnswersJson("[]");}attempts.save(attempt);roadmaps.update(stage.getId(),new ProgressRequest(stage.getContentProgress(),stage.getPracticeProgress(),stage.getProjectScore(),score));return new AttemptView(score,attempt.getAttemptedAt());}
    private RoadmapStage active(Long userId){return roadmaps.requireCurrent(userId).getStages().stream().filter(s->s.getState()==StageState.AVAILABLE||s.getState()==StageState.IN_PROGRESS||s.getState()==StageState.NEEDS_REVIEW).findFirst().orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"There is no active skill."));}
    private ProjectView view(UserProject p,RoadmapStage s){return new ProjectView(p==null?null:p.getId(),s.getId(),s.getSkillName(),s.getProjectIdea(),p==null?null:p.getGithubUrl(),p==null?null:p.getDemoUrl(),p==null?null:p.getNotes(),p==null?ProjectStatus.NOT_STARTED:p.getStatus(),p==null?0:p.getScore());}
    private List<QuestionView> questions(RoadmapStage s){var specs=questionBank.questions(s.getSkillName());return java.util.stream.IntStream.range(0,specs.size()).mapToObj(index->new QuestionView(index+1,specs.get(index).prompt(),specs.get(index).options())).toList();}
}
