# PathFinder AI Architecture

## System flow

```mermaid
flowchart LR
  UI[React + Vite] --> API[Spring Boot REST API]
  API --> AUTH[JWT + Spring Security]
  API --> RULES[Progression Engine]
  API --> AI[Groq AI Service]
  API --> DB[(MySQL)]
  AI --> VALIDATE[Structured output validation]
  VALIDATE --> RULES
```

The AI proposes and explains a path. It never owns progression state. `RoadmapService` validates the sequence, stores normalized stages, calculates mastery, checks the configurable completion threshold, and unlocks only the earliest locked stage after its direct prerequisite is verified.

## Mastery formula

`completion = content × 40% + practice × 20% + project × 20% + assessment × 20%`

A stage reaches `COMPLETED` only when the result is at least `COMPLETION_THRESHOLD` (80 by default). Otherwise it remains `IN_PROGRESS` or becomes `NEEDS_REVIEW`. The frontend cannot bypass this rule.

## AI resilience

`AiService` defines the provider boundary. `GroqAiService` uses the Groq OpenAI-compatible chat-completions endpoint. Missing credentials, provider failure, invalid JSON, or an unavailable model triggers curated deterministic learning paths and contextual explanations. Secrets exist only in environment variables.

## Security boundaries

- BCrypt cost 12 for password hashing.
- Stateless JWT authentication.
- SHA-256 hashes for password-reset tokens; raw tokens are never stored.
- Thirty-minute single-use reset tokens.
- DTO validation, CORS allowlist, generic authentication errors, and safe global error responses.
- Database and provider secrets are excluded from version control.

## Core entities

`UserAccount → LearnerProfile → LearningRoadmap → RoadmapStage`

`UserAccount → LearningHistory`

`UserAccount → PasswordResetToken`

The prototype keeps projects and assessments as weighted evidence fields on a roadmap stage. They can be normalized into dedicated tables without changing the progression contract.
