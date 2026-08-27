"use client";

import Link from "next/link";
import { ChangeEvent, FormEvent, ReactNode, useCallback, useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";

type StageState = "LOCKED" | "AVAILABLE" | "IN_PROGRESS" | "COMPLETED" | "NEEDS_REVIEW" | "PREVIOUSLY_KNOWN";
type Stage = {
  id: number; order: number; skillName: string; description: string; reason: string;
  learningObjectives: string[]; projectIdea: string; milestone: string; state: StageState;
  estimatedHours: number; difficulty: string; contentProgress: number; practiceProgress: number;
  projectScore: number; assessmentScore: number; completionScore: number;
  lessons: { title: string; explanation: string; example: string; practiceTask: string }[];
  resources: { title: string; type: string; url: string; provider: string }[];
};
type Roadmap = { id: number; careerGoal: string; summary: string; completionPercentage: number; stages: Stage[] };
type HistoryItem = { type: string; message: string; createdAt: string };
type Profile = { educationOrRole: string; careerGoal: string; targetSkill: string; experienceLevel: string; knownSkills: string[]; interests: string[]; completedCourses: string[]; learningObjectives: string[]; weeklyHours: number; preferredPace: string; targetTimeline: string; naturalLanguageGoal: string };
type Project = { stageId: number; skillName: string; projectIdea: string; githubUrl?: string; demoUrl?: string; notes?: string; status: string; score: number };
type ChatMessage = { role: "assistant" | "user"; content: string };
type ProfileSettings = { displayName: string; avatar: string };
type Assessment = { stageId: number; skillName: string; questions: { id: number; prompt: string; options: string[] }[]; recentAttempts: { score: number; attemptedAt: string }[] };
type StoredUser = { id?: number; email?: string; fullName?: string };

const nav = ["Overview", "My path", "Current skill", "Projects", "Progress", "AI assistant", "History"];
const icons = ["⌂", "↗", "◎", "▣", "▥", "✦", "◷"];

function initials(name: string) {
  return name.trim().split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase() || "PF";
}

function authToken() {
  return sessionStorage.getItem("pf_token") || localStorage.getItem("pf_token");
}

function currentStoredUser(): StoredUser {
  try {
    const raw = sessionStorage.getItem("pf_user") || localStorage.getItem("pf_user");
    return raw ? JSON.parse(raw) as StoredUser : {};
  } catch {
    return {};
  }
}

function profileSettingsKey(user: StoredUser) {
  const accountKey = user.id ?? user.email?.trim().toLowerCase() ?? "anonymous";
  return `pathfinder_profile_settings:${accountKey}`;
}

async function backend<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = authToken();
  if (!token) throw new Error("Your session has ended. Please sign in again.");
  const response = await fetch(`/api/backend/${path}`, {
    ...init,
    headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json", ...(init.headers || {}) },
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || "Unable to load your learning data.");
  return data as T;
}

export default function DemoDashboard() {
  const router = useRouter();
  const [active, setActive] = useState("Overview");
  const [roadmap, setRoadmap] = useState<Roadmap | null>(null);
  const [history, setHistory] = useState<HistoryItem[]>([]);
  const [profile, setProfile] = useState<Profile | null>(null);
  const [project, setProject] = useState<Project | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [question, setQuestion] = useState("");
  const [assistantLoading, setAssistantLoading] = useState(false);
  const [profileSettings, setProfileSettings] = useState<ProfileSettings>({ displayName: "PathFinder Learner", avatar: "" });
  const [assessment, setAssessment] = useState<Assessment | null>(null);
  const [quizAnswers, setQuizAnswers] = useState<Record<number, number>>({});
  const [quizResult, setQuizResult] = useState<number | null>(null);
  const [selectedStageId, setSelectedStageId] = useState<number | null>(null);

  const load = useCallback(async () => {
    try {
      const [roadmapData, historyData, profileData] = await Promise.all([
        backend<Roadmap>("roadmaps/current"), backend<HistoryItem[]>("history"), backend<Profile>("profile"),
      ]);
      setRoadmap(roadmapData);
      setHistory(historyData);
      setProfile(profileData);
      const activeStage = roadmapData.stages.find((stage) => ["AVAILABLE", "IN_PROGRESS", "NEEDS_REVIEW"].includes(stage.state));
      if (activeStage) {
        setSelectedStageId((value) => value ?? activeStage.id);
      }
      try { setProject(await backend<Project>("projects/current")); } catch { setProject(null); }
      try { setAssessment(await backend<Assessment>("assessments/current")); } catch { setAssessment(null); }
    } catch (cause) {
      const message = cause instanceof Error ? cause.message : "Unable to load your learning workspace.";
      setError(message);
      if (message.includes("session")) router.push("/login");
    } finally {
      setLoading(false);
    }
  }, [router]);

  useEffect(() => {
    const timer = window.setTimeout(() => { void load(); }, 0);
    return () => window.clearTimeout(timer);
  }, [load]);

  useEffect(() => {
    const timer = window.setTimeout(() => {
      try {
        const user = currentStoredUser();
        const saved = JSON.parse(localStorage.getItem(profileSettingsKey(user)) || "{}") as Partial<ProfileSettings>;
        setProfileSettings({ displayName: saved.displayName || user.fullName || "PathFinder Learner", avatar: saved.avatar || "" });
      } catch { /* Keep safe defaults when browser storage is unavailable. */ }
    }, 0);
    return () => window.clearTimeout(timer);
  }, []);

  const current = useMemo(() => roadmap?.stages.find((stage) => ["AVAILABLE", "IN_PROGRESS", "NEEDS_REVIEW"].includes(stage.state)), [roadmap]);
  const selectedStage = useMemo(() => roadmap?.stages.find((stage) => stage.id === selectedStageId) || current, [roadmap, selectedStageId, current]);
  const completedCount = useMemo(() => roadmap?.stages.filter((stage) => ["COMPLETED", "PREVIOUSLY_KNOWN"].includes(stage.state)).length || 0, [roadmap]);

  async function saveLessonProgress(contentProgress: number) {
    if (!current || selectedStage?.id !== current.id) return;
    setSaving(true); setError("");
    try {
      await backend(`skills/${current.id}/progress`, { method: "PUT", body: JSON.stringify({ contentProgress, practiceProgress: current.practiceProgress, projectScore: current.projectScore, assessmentScore: current.assessmentScore }) });
      await load();
    } catch (cause) { setError(cause instanceof Error ? cause.message : "Unable to save lesson progress."); }
    finally { setSaving(false); }
  }

  async function savePracticeProgress(practiceProgress: number) {
    if (!current || selectedStage?.id !== current.id) return;
    setSaving(true); setError("");
    try {
      await backend(`skills/${current.id}/progress`, { method: "PUT", body: JSON.stringify({ contentProgress: current.contentProgress, practiceProgress, projectScore: current.projectScore, assessmentScore: current.assessmentScore }) });
      await load();
    } catch (cause) { setError(cause instanceof Error ? cause.message : "Unable to save practice progress."); }
    finally { setSaving(false); }
  }

  async function saveFeedback(stageId: number, feedback: { difficulty: string; relevance: string; requestedAction: string; notes: string }) {
    setSaving(true); setError("");
    try {
      const result=await backend<{message:string}>(`skills/${stageId}/feedback`,{method:"PUT",body:JSON.stringify(feedback)});
      await load(); return result.message;
    } catch(cause){const message=cause instanceof Error?cause.message:"Unable to adapt the course.";setError(message);return message;}
    finally{setSaving(false);}
  }

  async function submitQuiz(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!assessment || assessment.questions.some((questionItem) => quizAnswers[questionItem.id] === undefined)) { setError("Answer every quiz question before submitting."); return; }
    setSaving(true); setError("");
    try {
      const result = await backend<{ score: number }>("assessments/current/submit", { method: "POST", body: JSON.stringify({ answers: assessment.questions.map((questionItem) => quizAnswers[questionItem.id]) }) });
      setQuizResult(result.score);
      await load();
    } catch (cause) { setError(cause instanceof Error ? cause.message : "Unable to submit the quiz."); }
    finally { setSaving(false); }
  }

  async function saveProject(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!project) return;
    setSaving(true); setError("");
    try {
      await backend("projects/current", { method: "PUT", body: JSON.stringify({ githubUrl: project.githubUrl || "", demoUrl: project.demoUrl || "", notes: project.notes || "", status: project.status }) });
      await load();
    } catch (cause) { setError(cause instanceof Error ? cause.message : "Unable to save project evidence."); }
    finally { setSaving(false); }
  }

  async function askAssistant(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const message = question.trim();
    if (!message || assistantLoading) return;
    setQuestion(""); setError(""); setMessages((items) => [...items, { role: "user", content: message }]); setAssistantLoading(true);
    try {
      const answer = await backend<{ answer: string }>("ai/chat", { method: "POST", body: JSON.stringify({ message }) });
      setMessages((items) => [...items, { role: "assistant", content: answer.answer }]);
    } catch (cause) { setError(cause instanceof Error ? cause.message : "The assistant could not respond."); }
    finally { setAssistantLoading(false); }
  }

  function saveProfileSettings(settings: ProfileSettings) {
    setProfileSettings(settings);
    localStorage.setItem(profileSettingsKey(currentStoredUser()), JSON.stringify(settings));
    const storage = sessionStorage.getItem("pf_user") ? sessionStorage : localStorage;
    const storedUser = storage.getItem("pf_user");
    if (storedUser) {
      try { storage.setItem("pf_user", JSON.stringify({ ...JSON.parse(storedUser), fullName: settings.displayName })); }
      catch { /* The profile screen is still saved independently. */ }
    }
  }

  if (loading) return <main className="dashboard-loading"><p>Loading your real learning progress…</p></main>;
  if (!roadmap) return <main className="dashboard-loading"><p>{error || "No roadmap exists yet."}</p><Link className="primary-button" href="/onboarding">Create your roadmap</Link></main>;

  const score = current?.completionScore || 0;
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link className="brand" href="/"><span className="brand-mark">P</span><span>PathFinder <b>AI</b></span></Link>
        <nav aria-label="Application navigation">{nav.map((item, index) => <button className={active === item ? "active" : ""} key={item} onClick={() => setActive(item)}><span aria-hidden="true">{icons[index]}</span>{item}</button>)}</nav>
        <div className="sidebar-goal"><span>CAREER GOAL</span><b>{roadmap.careerGoal}</b><div><i style={{ width: `${roadmap.completionPercentage}%` }} /></div><small>{roadmap.completionPercentage}% journey complete</small></div>
        <button type="button" className="sidebar-user" aria-label="Open profile settings" title="Open profile settings" onClick={() => setActive("Profile")}><span className={profileSettings.avatar ? "has-image" : ""} style={profileSettings.avatar ? { backgroundImage: `url(${profileSettings.avatar})` } : undefined} aria-hidden="true">{profileSettings.avatar ? "" : initials(profileSettings.displayName)}</span><div><b>{profileSettings.displayName}</b><small>{completedCount} verified skills</small></div><em aria-hidden="true">→</em></button>
      </aside>

      <main className="dashboard-main">
        <header className="dashboard-header"><div><span>Your learning workspace</span><h1>{active === "Overview" ? "Welcome back." : active}</h1></div><div className="header-actions"><Link className="outline-button" href="/">Back to home</Link></div></header>
        <section className="dashboard-intro"><p>{active === "AI assistant" ? "Ask for help grounded in your actual roadmap and current skill." : "Your progress below comes from your saved account—not sample data."}</p><span className="demo-badge">{active === "AI assistant" ? "Groq with safe fallback" : "Live learning data"}</span></section>
        {error && <p className="auth-error" role="alert">{error}</p>}

        {active === "AI assistant" ? <AssistantWorkspace current={current} messages={messages} question={question} setQuestion={setQuestion} loading={assistantLoading} submit={askAssistant} />
          : active === "My path" ? <RoadmapWorkspace roadmap={roadmap} openStage={(stage) => { setSelectedStageId(stage.id); setActive("Current skill"); }} />
          : active === "Current skill" ? <CourseWorkspace stage={selectedStage} isCurrent={selectedStage?.id === current?.id} assessment={assessment} answers={quizAnswers} setAnswers={setQuizAnswers} quizResult={quizResult} saving={saving} saveLesson={saveLessonProgress} savePractice={savePracticeProgress} saveFeedback={saveFeedback} submitQuiz={submitQuiz} />
          : active === "Projects" ? <ProjectWorkspace project={project} setProject={setProject} saving={saving} submit={saveProject} />
          : active === "Progress" ? <ProgressWorkspace roadmap={roadmap} current={current} completedCount={completedCount} assessment={assessment} profile={profile} />
          : active === "History" ? <HistoryWorkspace items={history} />
          : active === "Profile" ? <ProfileWorkspace profile={profile} settings={profileSettings} completedCount={completedCount} onSave={saveProfileSettings} />
          : <Overview roadmap={roadmap} current={current} score={score} completedCount={completedCount} setActive={setActive} />}
      </main>
    </div>
  );
}

function Overview({ roadmap, current, score, completedCount, setActive }: { roadmap: Roadmap; current?: Stage; score: number; completedCount: number; setActive: (value: string) => void }) {
  return <div className="dashboard-grid"><section className="current-skill-panel"><div className="panel-label"><span>CURRENT SKILL</span><b>{current?.state.replace("_", " ") || "ROADMAP COMPLETE"}</b></div><div className="skill-heading"><div><span className="skill-icon">{current?.skillName.slice(0, 2).toUpperCase() || "✓"}</span><div><h2>{current?.skillName || "All skills completed"}</h2><p>{current?.description || "Your required roadmap is complete."}</p></div></div><div className="score-ring" style={{ "--score": `${score * 3.6}deg` } as React.CSSProperties}><span><b>{score}%</b><small>mastery</small></span></div></div>{current && <><div className="why-line"><span>i</span><p><b>Why this now?</b> {current.reason}</p></div><EvidenceRows stage={current} /><button className="primary-button" onClick={() => setActive("Current skill")}>Update learning progress →</button></>}</section><aside className="today-panel"><div className="panel-label"><span>YOUR STARTING POINT</span><small>Saved account</small></div><h3>{completedCount === 0 ? "Start your first skill" : "Continue your active skill"}</h3><p>{completedCount === 0 ? "Nothing is marked complete. Begin with the first prerequisite in your roadmap." : `You have ${completedCount} verified or previously known skills.`}</p><button className="primary-button wide" onClick={() => setActive("Current skill")}>Open current skill <span>→</span></button></aside><section className="path-panel"><div className="section-head"><div><span>LEARNING JOURNEY</span><h2>The path to {roadmap.careerGoal}</h2></div><button onClick={() => setActive("My path")}>View full path</button></div><div className="horizontal-path">{roadmap.stages.slice(0, 6).map((stage, index) => <div className={`path-step ${stageClass(stage.state)}`} key={stage.id}><span>{stageSymbol(stage, index)}</span><b>{stage.skillName}</b><small>{stage.state.replace("_", " ")}</small></div>)}</div></section><section className="readiness-panel"><div><span>CAREER READINESS</span><h3>{roadmap.careerGoal}</h3></div><strong>{roadmap.completionPercentage}%</strong><p>{completedCount === 0 ? "No skills are completed yet." : `${completedCount} skills are verified or preserved.`}</p></section></div>;
}

function EvidenceRows({ stage }: { stage: Stage }) {
  const rows = [["Learning content", stage.contentProgress], ["Practice tasks", stage.practiceProgress], ["Project evidence", stage.projectScore], ["Assessment", stage.assessmentScore]] as const;
  return <div className="activity-list">{rows.map(([label, value]) => <div className={value === 100 ? "done" : ""} key={label}><span className="check">{value === 100 ? "✓" : ""}</span><span><b>{label}</b><small>{value}% recorded</small></span><em>{value}%</em></div>)}</div>;
}

function RoadmapWorkspace({ roadmap, openStage }: { roadmap: Roadmap; openStage: (stage: Stage) => void }) {
  return <section className="workspace-page"><div className="workspace-title"><div><span>My learning path</span><h2>{roadmap.careerGoal}</h2><p>{roadmap.summary}</p><div className="path-progress" role="progressbar" aria-label={`${roadmap.careerGoal} overall progress`} aria-valuemin={0} aria-valuemax={100} aria-valuenow={roadmap.completionPercentage}><i style={{ width: `${roadmap.completionPercentage}%` }} /><small>{roadmap.completionPercentage}% complete</small></div></div></div><div className="vertical-journey">{roadmap.stages.map((stage, index) => { const locked = stage.state === "LOCKED"; return <article className={stageClass(stage.state)} key={stage.id}><span>{stageSymbol(stage, index)}</span><div className="course-card"><header><small>Stage {index + 1}</small><b>{stage.state.replace("_", " ")}</b></header><h3>{stage.skillName}</h3><p>{stage.description}</p><footer><span>{stage.estimatedHours} hours</span><span>{stage.completionScore}% mastery</span>{locked ? <span className="course-locked">Complete the previous course to unlock</span> : <button type="button" className="course-open-button" aria-label={`Open ${stage.skillName} course`} onClick={() => openStage(stage)}>Open course <span aria-hidden="true">→</span></button>}</footer></div></article>; })}</div></section>;
}

function CourseWorkspace({ stage, isCurrent, assessment, answers, setAnswers, quizResult, saving, saveLesson, savePractice, saveFeedback, submitQuiz }: { stage?: Stage; isCurrent: boolean; assessment: Assessment | null; answers: Record<number, number>; setAnswers: React.Dispatch<React.SetStateAction<Record<number, number>>>; quizResult: number | null; saving: boolean; saveLesson: (progress: number) => void; savePractice: (progress: number) => void; saveFeedback: (stageId: number, feedback: { difficulty: string; relevance: string; requestedAction: string; notes: string }) => Promise<string>; submitQuiz: (event: FormEvent<HTMLFormElement>) => void }) {
  const [feedback, setFeedback] = useState({ difficulty: "JUST_RIGHT", relevance: "RELEVANT", requestedAction: "KEEP_PATH", notes: "" });
  const [feedbackNotice, setFeedbackNotice] = useState("");
  if (!stage) return <section className="workspace-page"><h2>Your roadmap is complete.</h2></section>;
  const lessons = stage.lessons?.length ? stage.lessons : stage.learningObjectives.map((title) => ({ title, explanation: `Understand ${title.toLowerCase()} and why it matters.`, example: "Create one small working example.", practiceTask: "Apply the concept independently." }));
  const completedLessons = Math.round((stage.contentProgress / 100) * lessons.length);
  async function adapt(event: FormEvent<HTMLFormElement>){event.preventDefault();setFeedbackNotice(await saveFeedback(stage!.id,feedback));}
  return <section className="workspace-page">
    <div className="workspace-title"><div><span>{isCurrent ? "CURRENT COURSE" : "COURSE REVIEW"}</span><h2>{stage.skillName}</h2><p>{stage.description}</p></div><strong>{stage.completionScore}%</strong></div>
    <div className="course-layout"><section className="course-lessons"><header><div><span>LEARNING MODULES</span><h3>Learn {stage.skillName}</h3></div><p>{completedLessons} of {lessons.length} lessons completed</p></header>
      {lessons.map((lesson, index) => { const done=index<completedLessons; return <article className={done?"lesson-complete":""} key={`${lesson.title}-${index}`}><span>{done?"✓":index+1}</span><div><h4>{lesson.title}</h4><p>{lesson.explanation}</p><details><summary>Example and practice</summary><p><b>Example:</b> {lesson.example}</p><p><b>Your task:</b> {lesson.practiceTask}</p></details>{isCurrent&&<button type="button" disabled={saving} onClick={()=>void saveLesson(Math.round(((done?index:index+1)/lessons.length)*100))}>{done?"Mark incomplete":"Mark lesson complete"}</button>}</div></article>; })}
      <div className="course-practice"><span>PRACTICE EVIDENCE</span><h3>Apply what you learned</h3><p>{stage.projectIdea}</p><p><b>Milestone:</b> {stage.milestone}</p>{isCurrent&&<button type="button" className="secondary-button" disabled={saving} onClick={()=>void savePractice(stage.practiceProgress===100?0:100)}>{stage.practiceProgress===100?"Practice completed ✓":"Mark guided practice complete"}</button>}</div>
      <div className="resource-list"><span>RECOMMENDED RESOURCES</span><h3>Learn from trusted providers</h3>{stage.resources?.map((resource)=><a href={resource.url} target="_blank" rel="noreferrer" key={resource.url}><div><b>{resource.title}</b><small>{resource.provider} · {resource.type}</small></div><span aria-hidden="true">↗</span></a>)}</div>
    </section><aside className="course-quiz"><span>SKILL-SPECIFIC KNOWLEDGE CHECK</span><h3>Quiz for {stage.skillName}</h3><p>Your subject quiz score is saved as assessment evidence and recalculates mastery.</p>
      {!isCurrent?<p className="review-notice">Quiz attempts are available only for your current unlocked course.</p>:assessment?<form onSubmit={submitQuiz}>{assessment.questions.map((questionItem,index)=><fieldset key={questionItem.id}><legend>{index+1}. {questionItem.prompt}</legend>{questionItem.options.map((option,optionIndex)=><label key={option}><input type="radio" name={`question-${questionItem.id}`} checked={answers[questionItem.id]===optionIndex} onChange={()=>setAnswers((value)=>({...value,[questionItem.id]:optionIndex}))}/><span>{option}</span></label>)}</fieldset>)}<button className="primary-button" disabled={saving}>{saving?"Checking…":"Submit skill quiz"}</button>{quizResult!==null&&<p className={quizResult>=80?"quiz-result success":"quiz-result"} role="status">Quiz score: {quizResult}%. {quizResult>=80?"Assessment standard met.":"Review weak concepts and try again."}</p>}</form>:<p>The quiz is loading.</p>}
      {isCurrent&&<form className="course-feedback" onSubmit={adapt}><span>ADAPT THIS COURSE</span><h3>Tell PathFinder what should change</h3><label>Difficulty<select value={feedback.difficulty} onChange={(event)=>setFeedback({...feedback,difficulty:event.target.value})}><option value="TOO_EASY">Too easy</option><option value="JUST_RIGHT">Just right</option><option value="TOO_HARD">Too hard</option></select></label><label>Relevance<select value={feedback.relevance} onChange={(event)=>setFeedback({...feedback,relevance:event.target.value})}><option value="RELEVANT">Relevant</option><option value="PARTLY_RELEVANT">Partly relevant</option><option value="NOT_RELEVANT">Not relevant</option></select></label><label>Requested change<select value={feedback.requestedAction} onChange={(event)=>setFeedback({...feedback,requestedAction:event.target.value})}><option value="KEEP_PATH">Keep this path</option><option value="MORE_PRACTICE">More practice</option><option value="EXPLAIN_DIFFERENTLY">Explain differently</option><option value="CHANGE_RESOURCE">Change resource priority</option></select></label><label>Optional note<textarea rows={3} maxLength={1000} value={feedback.notes} onChange={(event)=>setFeedback({...feedback,notes:event.target.value})}/></label><button className="secondary-button" disabled={saving}>Save and adapt</button>{feedbackNotice&&<p className="feedback-notice" role="status">{feedbackNotice}</p>}</form>}
    </aside></div></section>;
}

function ProjectWorkspace({ project, setProject, saving, submit }: { project: Project | null; setProject: React.Dispatch<React.SetStateAction<Project | null>>; saving: boolean; submit: (event: FormEvent<HTMLFormElement>) => void }) {
  if (!project) return <section className="workspace-page"><h2>No active project is available.</h2><p>Complete onboarding and start the current skill first.</p></section>;
  return <section className="workspace-page"><div className="workspace-title"><div><span>CURRENT PROJECT · {project.skillName}</span><h2>{project.projectIdea}</h2><p>Nothing is completed until you submit your own evidence.</p></div><strong>{project.score}%</strong></div><form className="project-form" onSubmit={submit}><label>Status<select value={project.status} onChange={(event) => setProject({ ...project, status: event.target.value })}><option value="NOT_STARTED">Not started</option><option value="IN_PROGRESS">In progress</option><option value="SUBMITTED">Submitted</option><option value="COMPLETED">Completed</option></select></label><label>GitHub repository<input type="url" value={project.githubUrl || ""} onChange={(event) => setProject({ ...project, githubUrl: event.target.value })} placeholder="https://github.com/your-name/project" /></label><label>Live project URL<input type="url" value={project.demoUrl || ""} onChange={(event) => setProject({ ...project, demoUrl: event.target.value })} /></label><label>Reflection notes<textarea rows={4} value={project.notes || ""} onChange={(event) => setProject({ ...project, notes: event.target.value })} /></label><button className="primary-button" disabled={saving}>{saving ? "Saving…" : "Save project evidence"}</button></form></section>;
}

function ProgressWorkspace({ roadmap, current, completedCount, assessment, profile }: { roadmap: Roadmap; current?: Stage; completedCount: number; assessment: Assessment | null; profile: Profile | null }) {
  const attempts=assessment?.recentAttempts||[]; const averageQuiz=attempts.length?Math.round(attempts.reduce((sum,item)=>sum+item.score,0)/attempts.length):0;
  const evidence=current?[{label:"Content",value:current.contentProgress},{label:"Practice",value:current.practiceProgress},{label:"Project",value:current.projectScore},{label:"Quiz",value:current.assessmentScore}]:[];
  const strongest=evidence.length?[...evidence].sort((a,b)=>b.value-a.value)[0]:null; const weakest=evidence.length?[...evidence].sort((a,b)=>a.value-b.value)[0]:null;
  const existing=roadmap.stages.filter((stage)=>["COMPLETED","PREVIOUSLY_KNOWN"].includes(stage.state)); const missing=roadmap.stages.filter((stage)=>!["COMPLETED","PREVIOUSLY_KNOWN"].includes(stage.state));
  return <section className="workspace-page"><div className="workspace-title"><div><span>PROGRESS, PATTERNS & SKILL GAPS</span><h2>Your evidence-based learning picture.</h2><p>Insights use saved progress, quiz attempts and your learner profile—not demo data.</p></div><strong>{roadmap.completionPercentage}%</strong></div><div className="progress-summary"><article><span>CURRENT MASTERY</span><strong>{current?.completionScore||0}%</strong><p>{current?.skillName||"Roadmap complete"}</p></article><article><span>VERIFIED SKILLS</span><strong>{completedCount}</strong><p>Backend-confirmed or preserved</p></article><article><span>QUIZ PATTERN</span><strong>{averageQuiz}%</strong><p>{attempts.length} recorded attempt{attempts.length===1?"":"s"}</p></article></div><div className="learning-patterns"><article><span>LEARNING PATTERN</span><h3>{weakest?`${weakest.label} needs attention`:"Complete your first activity"}</h3><p>{strongest&&weakest?`${strongest.label} is currently your strongest evidence at ${strongest.value}%. Focus next on ${weakest.label.toLowerCase()} at ${weakest.value}%.`:"PathFinder will identify strengths and weaknesses as evidence is recorded."}</p></article><article><span>PROFILE FIT</span><h3>{profile?.preferredPace||"Steady"} · {profile?.weeklyHours||0} hours/week</h3><p>Recommendations reflect {profile?.experienceLevel?.toLowerCase()||"your level"}, {profile?.interests?.join(", ")||"your interests"}, and a {profile?.targetTimeline||"flexible timeline"}.</p></article></div><div className="skill-gap-report"><header><div><span>VISIBLE SKILL-GAP ANALYSIS</span><h3>Required skills − existing evidence = remaining path</h3></div><b>{missing.length} gaps remaining</b></header><div><section><h4>Existing or verified</h4>{existing.length?existing.map((stage)=><span key={stage.id}>✓ {stage.skillName}</span>):<p>No roadmap skills verified yet.</p>}{profile?.completedCourses?.map((course)=><span key={course}>○ {course} (self-reported course)</span>)}</section><section><h4>Missing and ordered</h4>{missing.map((stage)=><span className={stage.id===current?.id?"current-gap":""} key={stage.id}>{stage.id===current?.id?"→":"○"} {stage.skillName} · {stage.state.replace("_"," ").toLowerCase()}</span>)}</section></div></div></section>;
}

function HistoryWorkspace({ items }: { items: HistoryItem[] }) {
  return <section className="workspace-page"><div className="workspace-title"><div><span>LEARNING HISTORY</span><h2>Your saved account activity.</h2><p>Only actions recorded by the backend appear here.</p></div></div><div className="history-timeline">{items.length ? items.map((item) => <article key={`${item.createdAt}-${item.message}`}><span>↗</span><div><b>{item.message}</b><p>{new Date(item.createdAt).toLocaleString()}</p></div></article>) : <p>No learning activity recorded yet.</p>}</div></section>;
}

function ProfileWorkspace({ profile, settings, completedCount, onSave }: { profile: Profile | null; settings: ProfileSettings; completedCount: number; onSave: (settings: ProfileSettings) => void }) {
  const [displayName, setDisplayName] = useState(settings.displayName);
  const [avatar, setAvatar] = useState(settings.avatar);
  const [notice, setNotice] = useState("");

  function choosePhoto(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    setNotice("");
    if (!file) return;
    if (!/^image\/(jpeg|png|webp)$/.test(file.type)) { setNotice("Choose a JPG, PNG, or WebP image."); return; }
    if (file.size > 5 * 1024 * 1024) { setNotice("Choose an image smaller than 5 MB."); return; }
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result !== "string") return;
      const photo = new window.Image();
      photo.onload = () => {
        const canvas = document.createElement("canvas");
        canvas.width = 320; canvas.height = 320;
        const context = canvas.getContext("2d");
        if (!context) return;
        const side = Math.min(photo.naturalWidth, photo.naturalHeight);
        context.drawImage(photo, (photo.naturalWidth - side) / 2, (photo.naturalHeight - side) / 2, side, side, 0, 0, 320, 320);
        setAvatar(canvas.toDataURL("image/jpeg", 0.82));
      };
      photo.src = reader.result;
    };
    reader.readAsDataURL(file);
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const cleanName = displayName.trim();
    if (!cleanName) { setNotice("Enter your name before saving."); return; }
    onSave({ displayName: cleanName, avatar });
    setDisplayName(cleanName);
    setNotice("Profile saved.");
  }

  return <section className="workspace-page"><div className="workspace-title"><div><span>LEARNER PROFILE</span><h2>{displayName}</h2><p>Make this workspace yours while keeping your learning record visible.</p></div></div><div className="profile-settings-layout"><form className="profile-settings-card" onSubmit={submit}><div className="profile-avatar-editor"><span className={avatar ? "profile-photo has-image" : "profile-photo"} style={avatar ? { backgroundImage: `url(${avatar})` } : undefined} role="img" aria-label={avatar ? `${displayName} profile photo` : `${displayName} initials`}>{avatar ? "" : initials(displayName)}</span><div><h3>Profile picture</h3><p>Your photo is cropped to a circle and saved on this device.</p><label className="secondary-button" htmlFor="profile-photo">Choose photo</label><input className="visually-hidden" id="profile-photo" type="file" accept="image/jpeg,image/png,image/webp" onChange={choosePhoto} />{avatar && <button className="text-action" type="button" onClick={() => setAvatar("")}>Remove photo</button>}</div></div><label htmlFor="profile-name">Display name<input id="profile-name" value={displayName} maxLength={80} autoComplete="name" onChange={(event) => setDisplayName(event.target.value)} /></label><button className="primary-button" type="submit">Save profile</button>{notice && <p className={notice === "Profile saved." ? "profile-notice success" : "profile-notice"} role="status">{notice}</p>}</form><aside className="profile-learning-card"><span>YOUR LEARNING IDENTITY</span><h3>{profile?.careerGoal || "Learning path"}</h3><dl><div><dt>Skills done</dt><dd>{completedCount}</dd></div><div><dt>Starting skills</dt><dd>{profile?.knownSkills.length || 0}</dd></div><div><dt>Weekly hours</dt><dd>{profile?.weeklyHours || 0}</dd></div></dl><p><b>Current role:</b> {profile?.educationOrRole || "Not provided"}</p><p><b>Starting point:</b> {profile?.knownSkills.join(", ") || "Starting from zero"}</p><div className="profile-detail-list"><section><h4>Learning objectives</h4><p>{profile?.learningObjectives?.join(" · ") || "Not provided"}</p></section><section><h4>Interests</h4><p>{profile?.interests?.join(" · ") || "Not provided"}</p></section><section><h4>Completed courses</h4><p>{profile?.completedCourses?.join(" · ") || "None reported"}</p></section><section><h4>Target timeline</h4><p>{profile?.targetTimeline || "Flexible"}</p></section></div></aside></div></section>;
}

function AssistantWorkspace({ current, messages, question, setQuestion, loading, submit }: { current?: Stage; messages: ChatMessage[]; question: string; setQuestion: (value: string) => void; loading: boolean; submit: (event: FormEvent<HTMLFormElement>) => void }) {
  const greeting = `I can help with ${current?.skillName || "your learning path"}. My guidance uses your saved roadmap and will not mark anything complete.`;
  return <section className="assistant-workspace"><aside className="assistant-context"><span className="context-label">CURRENT CONTEXT</span><h2>{current?.skillName || "Roadmap complete"}</h2><p>{current?.completionScore || 0}% mastery · {current?.state.replace("_", " ") || "Complete"}</p><div className="assistant-rule"><span>⌁</span><p><b>Progressive unlocking is active.</b> Advice stays focused on your current prerequisite.</p></div></aside><div className="assistant-chat"><div className="assistant-chat-head"><span className="ai-mark">✦</span><div><h2>PathFinder Assistant</h2><p>Groq when configured, safe roadmap fallback otherwise</p></div></div><div className="message-list" aria-live="polite"><div className="chat-message assistant"><span className="message-avatar">P</span><p>{greeting}</p></div>{messages.map((message, index) => <div className={`chat-message ${message.role}`} key={`${message.role}-${index}`}>{message.role === "assistant" && <span className="message-avatar">P</span>}{message.role === "assistant" ? <FormattedMessage content={message.content} /> : <p>{message.content}</p>}</div>)}{loading && <div className="chat-message assistant"><span className="message-avatar">P</span><p>Thinking…</p></div>}</div><form className="assistant-form" onSubmit={submit}><label htmlFor="assistant-question">Ask about your current skill</label><div><textarea id="assistant-question" value={question} onChange={(event) => setQuestion(event.target.value)} maxLength={1500} rows={2} /><button type="submit" disabled={!question.trim() || loading}>↑</button></div></form></div></section>;
}

function FormattedMessage({ content }: { content: string }) {
  const lines = content.replace(/\r/g, "").split("\n");
  const blocks: ReactNode[] = [];
  let index = 0;
  while (index < lines.length) {
    const line = lines[index].trim();
    if (!line) { index += 1; continue; }
    if (line.startsWith("|") && line.endsWith("|")) {
      const rows: string[][] = [];
      while (index < lines.length && lines[index].trim().startsWith("|") && lines[index].trim().endsWith("|")) {
        rows.push(lines[index].trim().split("|").slice(1, -1).map((cell) => cell.trim()));
        index += 1;
      }
      const usableRows = rows.filter((row) => !row.every((cell) => /^:?-{3,}:?$/.test(cell)));
      if (usableRows.length) blocks.push(<div className="markdown-table-wrap" key={`table-${index}`}><table><thead><tr>{usableRows[0].map((cell, cellIndex) => <th key={cellIndex}>{inlineMarkdown(cell)}</th>)}</tr></thead><tbody>{usableRows.slice(1).map((row, rowIndex) => <tr key={rowIndex}>{row.map((cell, cellIndex) => <td key={cellIndex}>{inlineMarkdown(cell)}</td>)}</tr>)}</tbody></table></div>);
      continue;
    }
    if (/^#{1,3}\s+/.test(line)) { blocks.push(<h3 key={`heading-${index}`}>{inlineMarkdown(line.replace(/^#{1,3}\s+/, ""))}</h3>); index += 1; continue; }
    if (/^[-*]\s+/.test(line)) {
      const items: string[] = [];
      while (index < lines.length && /^[-*]\s+/.test(lines[index].trim())) { items.push(lines[index].trim().replace(/^[-*]\s+/, "")); index += 1; }
      blocks.push(<ul key={`list-${index}`}>{items.map((item, itemIndex) => <li key={itemIndex}>{inlineMarkdown(item)}</li>)}</ul>); continue;
    }
    if (/^\d+\.\s+/.test(line)) {
      const items: string[] = [];
      while (index < lines.length && /^\d+\.\s+/.test(lines[index].trim())) { items.push(lines[index].trim().replace(/^\d+\.\s+/, "")); index += 1; }
      blocks.push(<ol key={`ordered-${index}`}>{items.map((item, itemIndex) => <li key={itemIndex}>{inlineMarkdown(item)}</li>)}</ol>); continue;
    }
    blocks.push(<p key={`paragraph-${index}`}>{inlineMarkdown(line)}</p>);
    index += 1;
  }
  return <div className="markdown-message">{blocks}</div>;
}

function inlineMarkdown(value: string) {
  return value.split(/(\*\*[^*]+\*\*)/g).filter(Boolean).map((part, index) => part.startsWith("**") && part.endsWith("**") ? <strong key={index}>{part.slice(2, -2)}</strong> : <span key={index}>{part}</span>);
}

function stageClass(state: StageState) { return state === "COMPLETED" || state === "PREVIOUSLY_KNOWN" ? "complete" : state === "LOCKED" ? "locked" : state === "AVAILABLE" ? "available" : "current"; }
function stageSymbol(stage: Stage, index: number) { return stage.state === "COMPLETED" || stage.state === "PREVIOUSLY_KNOWN" ? "✓" : stage.state === "LOCKED" ? "⌑" : String(index + 1); }
