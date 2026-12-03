# PathFinder AI

PathFinder AI is an intelligent personalized learning-path platform that understands a learner's starting point, creates an explainable prerequisite-aware roadmap, verifies mastery through evidence, and unlocks one meaningful skill at a time.

The primary learner experience is the React application at the repository root. It communicates with the Spring Boot backend through the same-origin `/api/backend/\\\*` proxy.

## Problem Statement

Online learners have access to thousands of courses and resources, but they often struggle to determine:

* What to learn first
* Which prerequisite skills they are missing
* Which resources are relevant to their career goal
* Whether they have genuinely mastered a skill
* What they should learn after completing the current skill

Traditional recommendation systems commonly provide disconnected course lists. They do not sufficiently consider the learner's existing knowledge, preferred learning style, available time, dependencies between skills, or verified progress.

## Proposed Solution

PathFinder AI combines structured learner profiling, Groq-assisted skill-gap analysis, prerequisite-aware roadmap generation, projects, assessments, learning resources, feedback-based adaptation, and explainable recommendations.

Its central innovation is **Progressive Skill Unlocking**:

1. The earliest incomplete required skill becomes available.
2. Later prerequisite-dependent skills remain locked.
3. Learning content, practice, a project, and an assessment produce a weighted mastery score.
4. When mastery reaches 80%, the backend marks the skill as complete.
5. Only the next valid prerequisite-aware skill is unlocked.
6. Weak performance produces revision guidance instead of premature progression.

## Key Features

* Secure registration and login using Spring Security, BCrypt, and JWT
* Forgot-password and reset-password workflow with hashed, expiring, single-use tokens
* Conversational natural-language goal discovery
* Learner profiling for interests, objectives, experience, existing skills, completed courses, preferred learning style, pace, schedule, and timeline
* Groq-powered skill-gap analysis and roadmap generation
* Deterministic fallback roadmaps when Groq is unavailable
* Ordered learning paths with prerequisites and milestones
* Visible skill-gap analysis
* Preservation of compatible existing and completed skills
* Clickable skill and course workspaces
* Detailed lessons, examples, practice tasks, projects, and authoritative resources
* Skill-specific quizzes
* Weighted evidence-based mastery calculation
* Learner feedback controls for difficulty, relevance, practice, and explanations
* Backend-enforced progression states
* Context-aware AI assistant grounded in the learner's current roadmap
* Progress, milestone, history, project, assessment, profile, and settings views
* Responsive white-and-blue interface for desktop and mobile
* Accessible labels, keyboard focus states, errors, empty states, and disabled controls

## Mastery Calculation

PathFinder AI calculates skill mastery using four forms of evidence:

|Evidence|Weight|
|-|-:|
|Learning content|40%|
|Practice|20%|
|Project|20%|
|Assessment|20%|

A skill is completed when the combined mastery score reaches the configured completion threshold, which is 80% by default.

## Progression States

The backend controls the following stage states:

* `LOCKED`
* `AVAILABLE`
* `IN\\\_PROGRESS`
* `COMPLETED`
* `NEEDS\\\_REVIEW`
* `PREVIOUSLY\\\_KNOWN`

The AI may recommend and explain a roadmap, but it cannot directly mark a skill as complete or unlock another skill. These decisions are enforced deterministically by the backend.

## Technology Stack

|Layer|Technology|
|-|-|
|Frontend|React 19, Vinext, Vite, TypeScript, CSS|
|Backend|Java, Spring Boot, Spring Web, Spring Data JPA, Spring Security|
|Database|MySQL 8|
|Authentication|JWT and BCrypt|
|AI integration|Groq OpenAI-compatible Chat Completions API|
|Deployment support|Docker and Render|

## Project Structure

```text
PathFinder-AI/
├── app/                  Application routes, styles and API proxy
├── components/           Main reusable interface components
├── backend/              Spring Boot REST API source
│   ├── src/main/         Application source
│   ├── src/test/         Backend tests
│   └── pom.xml           Maven configuration
├── database/             MySQL schema
├── docs/                 Architecture, API and coverage documentation
├── public/               Public frontend assets
├── scripts/              Build and environment scripts
├── tests/                Frontend rendering tests
├── docker-compose.yml    Local container configuration
├── render.yaml           Render deployment blueprint
├── package.json          Frontend scripts and dependencies
└── README.md             Project documentation
```

## Prerequisites

Install the following software before running the project:

* Java 17 or later
* Maven 3.9 or later
* Node.js 20 or later
* npm
* MySQL 8
* Git
* Groq API key for live AI responses

The application includes deterministic fallbacks, so supported learning paths can still be demonstrated without a Groq API key.

## Local Setup

### 1\. Clone the Repository

```powershell
git clone https://github.com/srijay-2312/PathFinder-AI.git
cd PathFinder-AI
```

### 2\. Create the MySQL Database

Open MySQL:

```powershell
mysql -u root -p
```

Create the database and application user:

```sql
CREATE DATABASE IF NOT EXISTS pathfinder\\\_ai;

CREATE USER IF NOT EXISTS 'pathfinder'@'localhost'
IDENTIFIED BY 'YOUR\\\_MYSQL\\\_PASSWORD';

GRANT ALL PRIVILEGES ON pathfinder\\\_ai.\\\*
TO 'pathfinder'@'localhost';

FLUSH PRIVILEGES;
EXIT;
```

Replace `YOUR\\\_MYSQL\\\_PASSWORD` with a strong local password. Do not commit it to GitHub.

### 3\. Configure Environment Variables

Open PowerShell in the project root:

```powershell
$env:DB\\\_URL='jdbc:mysql://localhost:3306/pathfinder\\\_ai?useSSL=false\\\&allowPublicKeyRetrieval=true\\\&serverTimezone=UTC'
$env:DB\\\_USERNAME='pathfinder'
$env:DB\\\_PASSWORD='YOUR\\\_MYSQL\\\_PASSWORD'
$env:JWT\\\_SECRET='replace-with-at-least-32-random-characters'
$env:GROQ\\\_API\\\_KEY='YOUR\\\_GROQ\\\_API\\\_KEY'
$env:PATHFINDER\\\_BACKEND\\\_URL='http://localhost:8080'
```

Use your actual local credentials. Never commit database passwords, JWT secrets, or API keys.

### 4\. Start the Backend

Open the first PowerShell window:

```powershell
cd backend
mvn spring-boot:run
```

A successful backend startup includes:

```text
Tomcat started on port 8080
Started PathFinderApplication
```

### 5\. Start the Frontend

Open a second PowerShell window in the project root:

```powershell
npm install
$env:PATHFINDER\\\_BACKEND\\\_URL='http://localhost:8080'
npm run dev
```

Open:

```text
http://localhost:5173
```

## Testing

### Backend Tests

```powershell
cd backend
mvn test
```

### Frontend Production Build

```powershell
npm run build
```

Automated frontend unit tests are not yet included; the CI frontend job currently verifies that the production build completes. Backend unit tests are run separately with Maven.

### Focused Frontend Lint

```powershell
npx eslint app components
```

## Core Demonstration Flow

1. Register a new learner account.
2. Sign in and describe a career goal conversationally.
3. Complete the structured learner profile.
4. Generate a personalized prerequisite-aware learning path.
5. Review the visible skill-gap analysis.
6. Open the current skill workspace.
7. Complete lessons and practice activities.
8. Submit project evidence.
9. Take the skill-specific quiz.
10. Show the weighted mastery calculation.
11. Reach the completion threshold and unlock the next skill.
12. Ask the AI assistant why the next skill was recommended.
13. Submit difficulty or relevance feedback.
14. Review progress, milestones, learning patterns, history, and profile settings.

## AI Implementation

The backend uses an `AiService` abstraction to keep the application independent of a single provider.

`GroqAiService`:

* Interprets natural-language learning goals
* Includes the complete learner profile in the prompt
* Generates ordered structured roadmaps
* Recommends lessons, projects, resources, and milestones
* Explains why each skill is required
* Answers learner questions using current roadmap context
* Falls back safely when the provider is unavailable

AI output is used for recommendations and explanations. Evidence scoring, stage completion, and progressive unlocking are enforced by deterministic backend services.

## Security

* Passwords are hashed using BCrypt.
* Protected endpoints require JWT authentication.
* Password-reset tokens are hashed, expiring, and single-use.
* API keys and secrets are read from environment variables.
* Real credentials must never be committed.
* AI cannot directly change verified learner progress.
* The source submission excludes environment files and generated build artifacts.

## Deployment

The project includes Docker and Render configurations.

For a production deployment:

1. Deploy the Spring Boot backend.
2. Provision a managed MySQL 8 database.
3. Configure backend environment variables.
4. Deploy the repository-root frontend.
5. Set `PATHFINDER\\\_BACKEND\\\_URL` to the public backend HTTPS URL.
6. Add the frontend domain to `CORS\\\_ALLOWED\\\_ORIGINS`.
7. Set `FRONTEND\\\_URL` to the deployed frontend address.
8. Keep `APP\\\_DEV\\\_MODE=false`.

Until a complete public backend and MySQL database are deployed, evaluators should use the local setup instructions above to run the fully functional application.

## Documentation

* [Architecture](docs/ARCHITECTURE.md)
* [API Documentation](docs/API.md)
* [Requirements Coverage](docs/REQUIREMENTS_COVERAGE.md)

## Hackathon Judging Alignment

|Criterion|Project Evidence|
|-|-|
|Problem understanding and solution design|Learner profiling, skill-gap analysis and prerequisite-aware progression|
|Functionality and completeness|Authentication, onboarding, roadmap, courses, quizzes, projects, feedback and dashboard|
|AI/ML implementation|Groq-assisted goal interpretation, structured recommendations and explainable assistance|
|Innovation and creativity|Progressive Skill Unlocking and evidence-based mastery|
|User experience|Responsive learner-focused interface with accessible controls|
|Performance and code quality|Layered backend, normalized persistence, DTO validation, centralized errors and environment configuration|

## Team

**Team Name:** Qorvex

### Team Members

* Srijay M
* Sunthosh S
* Shrisanth R
* Yogesh P M
* Vigas N K

## Submission Notes

* Dependency folders are excluded from the submission ZIP.
* Compiled classes, executable JARs, caches, logs, and generated build output are excluded.
* Evaluators should install dependencies and run the backend from source.
* GitHub repository, demo-video URL, and final access information are supplied separately in the submission form.

## License

This project was developed by Team Qorvex for educational and hackathon purposes.

