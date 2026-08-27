# Problem-statement coverage

This matrix links every requested concept to a working product surface and backend behavior. It is intended for judges, reviewers, and maintainers.

| Requirement | Implementation evidence | Completion |
|---|---|---|
| Natural-language conversational goals | Goal-discovery conversation in onboarding; `POST /api/ai/onboarding/chat`; Groq JSON interpretation with safe fallback | Complete |
| Rich learner profile | Role, career goal, target skill, experience, known skills, completed courses, interests, objectives, learning style, pace, weekly hours, and timeline stored in MySQL | Complete |
| Relevant courses, projects, and resources | AI/fallback roadmap stages include course modules, project ideas, milestones, and curated authoritative resource URLs | Complete |
| Personalized path with prerequisites | Ordered stages and deterministic state machine; only the earliest incomplete prerequisite is available | Complete |
| Explainable AI assistant | Groq receives profile, objective, evidence, current stage, and learner feedback context; it explains fit and next action without changing progress | Complete |
| Progress dashboard | Career completion, current mastery, verified skills, quiz pattern, evidence strengths/weaknesses, remaining gaps, history, and next action | Complete |
| Learning-pattern analysis | Strongest and weakest evidence dimensions and quiz trend are calculated from saved account activity | Complete |
| Skill-gap identification | Required roadmap stages are compared against known, completed-course, and backend-verified evidence | Complete |
| Adaptive suggestions | Difficulty, relevance, resource, and practice feedback modifies the active stage and is included in future assistant context | Complete |
| Measurable mastery | Content 40%, practice 20%, project 20%, and skill-specific assessment 20%; next stage unlocks only at configured threshold | Complete |
| Safe AI architecture | Groq secret remains server-side; structured validation, deterministic fallbacks, and backend-owned progression rules | Complete |
| Responsive and accessible UI | Mobile breakpoints, readable 12px+ copy, semantic buttons/forms, keyboard focus, labels, status messages, and circular photo alternative | Complete |

## Important product rule

Self-reported known skills or completed courses are preserved as `PREVIOUSLY_KNOWN`. A learner who reports no knowledge starts at zero; no course, task, project, or assessment is automatically marked complete.
