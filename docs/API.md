# API overview

All protected endpoints require `Authorization: Bearer <JWT>`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create a BCrypt-secured learner account |
| POST | `/api/auth/login` | Authenticate and issue a JWT |
| POST | `/api/auth/forgot-password` | Create an expiring reset token |
| POST | `/api/auth/reset-password` | Consume a reset token once |
| POST | `/api/onboarding` | Save the structured learner profile |
| GET/PUT | `/api/profile` | Read or update learner context |
| POST | `/api/ai/onboarding/chat` | Interpret a natural-language learner goal |
| POST | `/api/ai/generate-roadmap` | Generate, validate, and persist a roadmap |
| GET | `/api/roadmaps/current` | Return the active roadmap and all stage states |
| PUT | `/api/skills/{id}/progress` | Calculate mastery and conditionally unlock the next stage |
| PUT | `/api/skills/{id}/feedback` | Save feedback and adapt the current course |
| GET/PUT | `/api/projects/current` | Read or submit current-skill project evidence |
| GET | `/api/assessments/current` | Load the current skill assessment |
| POST | `/api/assessments/current/submit` | Score and persist an assessment attempt |
| POST | `/api/ai/chat` | Ask a context-aware roadmap question |
| GET | `/api/history` | Read recommendation and progression history |

### Progress request

```json
{
  "contentProgress": 100,
  "practiceProgress": 100,
  "projectScore": 80,
  "assessmentScore": 85
}
```

The server returns the updated stage, the newly unlocked stage when applicable, and an explainable progression message.

### Goal discovery request

```json
{
  "message": "I know a little Excel and want to become a data analyst in six months."
}
```

The response contains a suggested career goal, measurable objectives, interests, a conversational reply, and whether the safe fallback was used.

### Course feedback request

```json
{
  "difficulty": "TOO_HARD",
  "relevance": "RELEVANT",
  "requestedAction": "MORE_PRACTICE",
  "notes": "I need another worked example before the quiz."
}
```

Valid difficulty values are `TOO_EASY`, `JUST_RIGHT`, and `TOO_HARD`. Valid requested actions are `MORE_PRACTICE`, `EXPLAIN_DIFFERENTLY`, `CHANGE_RESOURCE`, and `KEEP_PATH`.
