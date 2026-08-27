"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";

function authToken() {
  return sessionStorage.getItem("pf_token") || localStorage.getItem("pf_token");
}

export default function OnboardingExperience() {
  const router = useRouter();
  const [step, setStep] = useState(0);
  const [goal, setGoal] = useState("");
  const [careerGoal, setCareerGoal] = useState("Full Stack Java Developer");
  const [skills, setSkills] = useState("");
  const [completedCourses, setCompletedCourses] = useState("");
  const [objectives, setObjectives] = useState("");
  const [hours, setHours] = useState(8);
  const [experienceLevel, setExperienceLevel] = useState("BEGINNER");
  const [role, setRole] = useState("Computer Science student");
  const [interests, setInterests] = useState("Web development, problem solving");
  const [learningStyle, setLearningStyle] = useState("PROJECT_BASED");
  const [pace, setPace] = useState("Steady");
  const [timeline, setTimeline] = useState("6 months");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [goalChatBusy, setGoalChatBusy] = useState(false);
  const [goalMessages, setGoalMessages] = useState<{ role: "assistant" | "user"; content: string }[]>([
    { role: "assistant", content: "Tell me what you want to achieve, why it matters to you, and anything you already know." },
  ]);

  async function discussGoal() {
    const message=goal.trim(); const token=authToken();
    if(!message){setError("Describe your learning goal first.");return;}
    if(!token){router.push("/login");return;}
    setGoalChatBusy(true);setError("");setGoalMessages((items)=>[...items,{role:"user",content:message}]);
    try{
      const response=await fetch("/api/backend/ai/onboarding/chat",{method:"POST",headers:{Authorization:`Bearer ${token}`,"Content-Type":"application/json"},body:JSON.stringify({message:goalMessages.map((item)=>`${item.role}: ${item.content}`).join("\n")+`\nuser: ${message}`})});
      const data=await response.json().catch(()=>({})); if(!response.ok)throw new Error(data.message||"Unable to interpret your goal.");
      setGoalMessages((items)=>[...items,{role:"assistant",content:data.reply}]);
      if(data.suggestedCareerGoal)setCareerGoal(data.suggestedCareerGoal);
      if(data.suggestedObjectives?.length)setObjectives(data.suggestedObjectives.join(", "));
      if(data.suggestedInterests?.length)setInterests(data.suggestedInterests.join(", "));
      setGoal("");
    }catch(cause){setError(cause instanceof Error?cause.message:"Unable to interpret your goal.");}
    finally{setGoalChatBusy(false);}
  }

  async function finish() {
    const token = authToken();
    if (!token) {
      router.push("/login");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const profileResponse = await fetch("/api/backend/onboarding", {
        method: "POST",
        headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          educationOrRole: role,
          careerGoal,
          targetSkill: careerGoal,
          experienceLevel,
          knownSkills: skills.split(",").map((skill) => skill.trim()).filter(Boolean),
          interests: interests.split(",").map((interest) => interest.trim()).filter(Boolean),
          completedCourses: completedCourses.split(",").map((course) => course.trim()).filter(Boolean),
          learningObjectives: objectives.split(",").map((objective) => objective.trim()).filter(Boolean),
          learningStyle,
          weeklyHours: hours,
          preferredPace: pace,
          targetTimeline: timeline,
          naturalLanguageGoal: [goalMessages.filter((item)=>item.role==="user").map((item)=>item.content).join(" "),goal.trim()].filter(Boolean).join(" ") || `I want to become a ${careerGoal}.`,
        }),
      });
      const profileData = await profileResponse.json().catch(() => ({}));
      if (!profileResponse.ok) throw new Error(profileData.message || "Unable to save your learner profile.");

      const roadmapResponse = await fetch("/api/backend/ai/generate-roadmap", {
        method: "POST",
        headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json" },
      });
      const roadmapData = await roadmapResponse.json().catch(() => ({}));
      if (!roadmapResponse.ok) throw new Error(roadmapData.message || "Unable to generate your roadmap.");

      const storage = sessionStorage.getItem("pf_user") ? sessionStorage : localStorage;
      const savedUser = JSON.parse(storage.getItem("pf_user") || "{}");
      storage.setItem("pf_user", JSON.stringify({ ...savedUser, onboardingComplete: true }));
      localStorage.setItem("pathfinder_profile", JSON.stringify({ goal, careerGoal, skills, hours }));
      router.push("/dashboard");
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : "Unable to complete onboarding.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="onboarding-shell">
      <header><Link className="brand" href="/"><span className="brand-mark">P</span><span>PathFinder <b>AI</b></span></Link><span>STEP {step + 1} OF 3</span></header>
      <div className="onboarding-progress"><i style={{ width: `${((step + 1) / 3) * 100}%` }} /></div>
      <section>
        {error && <p className="auth-error" role="alert">{error}</p>}
        {step === 0 && <><span>CONVERSATIONAL GOAL DISCOVERY</span><h1>Where do you want to go?</h1><p>Talk to PathFinder naturally. It will clarify your direction and convert it into measurable objectives.</p><div className="goal-conversation" aria-live="polite">{goalMessages.map((item,index)=><p className={item.role} key={`${item.role}-${index}`}><b>{item.role==="assistant"?"PathFinder":"You"}</b>{item.content}</p>)}</div><label>Your message<textarea rows={3} value={goal} onChange={(event) => setGoal(event.target.value)} placeholder="Example: I enjoy building websites and want to become a Java full-stack developer in six months." /></label><button type="button" className="secondary-button discuss-goal" disabled={goalChatBusy||!goal.trim()} onClick={discussGoal}>{goalChatBusy?"Understanding your goal…":"Discuss this goal →"}</button><div className="onboarding-fields"><label>Career direction<input value={careerGoal} onChange={(event) => setCareerGoal(event.target.value)} /></label><label>Target timeline<select value={timeline} onChange={(event) => setTimeline(event.target.value)}><option>3 months</option><option>6 months</option><option>12 months</option></select></label></div><label>Learning objectives<textarea rows={2} value={objectives} onChange={(event)=>setObjectives(event.target.value)} placeholder="Example: Build REST APIs, create React interfaces, deploy a full-stack project" /></label></>}
        {step === 1 && <><span>YOUR STARTING POINT</span><h1>What do you already know?</h1><p>Leave these blank if you are starting from zero. Self-reported experience is preserved separately from verified progress.</p><label>Known skills<input value={skills} onChange={(event) => setSkills(event.target.value)} placeholder="Example: HTML, basic Java" /></label><label>Completed courses<input value={completedCourses} onChange={(event)=>setCompletedCourses(event.target.value)} placeholder="Example: Java Foundations, SQL Basics" /></label><div className="onboarding-fields"><label>Experience level<select value={experienceLevel} onChange={(event) => setExperienceLevel(event.target.value)}><option value="BEGINNER">Beginner</option><option value="INTERMEDIATE">Intermediate</option><option value="ADVANCED">Advanced</option></select></label><label>Current role<input value={role} onChange={(event) => setRole(event.target.value)} /></label></div><label>Interests<input value={interests} onChange={(event) => setInterests(event.target.value)} /></label></>}
        {step === 2 && <><span>YOUR LEARNING RHYTHM</span><h1>Make the path fit your week.</h1><p>Your available time and preferred style shape the pace—not the prerequisite order.</p><div className="onboarding-fields"><label>Weekly hours<input type="number" min={1} max={40} value={hours} onChange={(event) => setHours(Number(event.target.value))} /></label><label>Learning style<select value={learningStyle} onChange={(event) => setLearningStyle(event.target.value)}><option value="PROJECT_BASED">Project-based</option><option value="HANDS_ON">Hands-on</option><option value="READING">Reading</option><option value="VIDEO">Video</option><option value="MIXED">Mixed</option></select></label><label>Preferred pace<select value={pace} onChange={(event) => setPace(event.target.value)}><option>Steady</option><option>Relaxed</option><option>Intensive</option></select></label><label>Session length<select><option>30 minutes</option><option>45 minutes</option><option>60 minutes</option></select></label></div></>}
        <footer><button type="button" className="secondary-button" disabled={step === 0 || busy} onClick={() => setStep((current) => current - 1)}>Back</button>{step < 2 ? <button type="button" className="primary-button" disabled={busy || (step === 0 && !careerGoal.trim())} onClick={() => setStep((current) => current + 1)}>Continue →</button> : <button type="button" className="primary-button" disabled={busy} onClick={finish}>{busy ? "Generating your roadmap…" : "Generate my roadmap →"}</button>}</footer>
      </section>
    </main>
  );
}
