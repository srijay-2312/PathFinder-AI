CREATE DATABASE IF NOT EXISTS pathfinder_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pathfinder_ai;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'LEARNER',
  onboarding_complete BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  INDEX idx_users_email (email)
);

CREATE TABLE IF NOT EXISTS learner_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  education_or_role VARCHAR(120), career_goal VARCHAR(160) NOT NULL, target_skill VARCHAR(120),
  experience_level VARCHAR(30) NOT NULL, known_skills TEXT, interests TEXT, completed_courses TEXT,
  learning_objectives TEXT, natural_language_goal TEXT,
  learning_style VARCHAR(30), weekly_hours INT NOT NULL, preferred_pace VARCHAR(30), target_timeline VARCHAR(80),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT chk_weekly_hours CHECK (weekly_hours BETWEEN 1 AND 80)
);

CREATE TABLE IF NOT EXISTS learning_roadmaps (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, career_goal VARCHAR(160) NOT NULL,
  summary TEXT, active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_roadmap_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_roadmap_user_active (user_id, active)
);

CREATE TABLE IF NOT EXISTS roadmap_stages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, roadmap_id BIGINT NOT NULL, order_index INT NOT NULL,
  skill_name VARCHAR(120) NOT NULL, description TEXT, reason TEXT, learning_objectives TEXT,
  lesson_content LONGTEXT, learning_resources LONGTEXT,
  project_idea VARCHAR(220), milestone VARCHAR(120), state VARCHAR(30) NOT NULL,
  estimated_hours INT NOT NULL DEFAULT 1, difficulty VARCHAR(30), content_progress INT NOT NULL DEFAULT 0,
  practice_progress INT NOT NULL DEFAULT 0, project_score INT NOT NULL DEFAULT 0,
  assessment_score INT NOT NULL DEFAULT 0, completion_score INT NOT NULL DEFAULT 0,
  started_at TIMESTAMP(6) NULL, completed_at TIMESTAMP(6) NULL,
  difficulty_feedback VARCHAR(30), relevance_feedback VARCHAR(30), requested_action VARCHAR(40), feedback_notes VARCHAR(1000),
  CONSTRAINT fk_stage_roadmap FOREIGN KEY (roadmap_id) REFERENCES learning_roadmaps(id) ON DELETE CASCADE,
  CONSTRAINT uk_roadmap_stage_order UNIQUE (roadmap_id, order_index),
  CONSTRAINT chk_stage_scores CHECK (content_progress BETWEEN 0 AND 100 AND practice_progress BETWEEN 0 AND 100 AND project_score BETWEEN 0 AND 100 AND assessment_score BETWEEN 0 AND 100 AND completion_score BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS learning_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, type VARCHAR(30) NOT NULL,
  message VARCHAR(500) NOT NULL, created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_history_user_created (user_id, created_at)
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, token_hash VARCHAR(64) NOT NULL UNIQUE,
  expires_at TIMESTAMP(6) NOT NULL, used BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_reset_token_hash (token_hash)
);

CREATE TABLE IF NOT EXISTS user_projects (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, stage_id BIGINT NOT NULL UNIQUE,
  github_url VARCHAR(500), demo_url VARCHAR(500), notes TEXT, status VARCHAR(30) NOT NULL,
  score INT NOT NULL DEFAULT 0, updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_project_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_project_stage FOREIGN KEY (stage_id) REFERENCES roadmap_stages(id) ON DELETE CASCADE,
  CONSTRAINT uk_user_stage_project UNIQUE (user_id, stage_id)
);

CREATE TABLE IF NOT EXISTS assessment_attempts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, stage_id BIGINT NOT NULL,
  score INT NOT NULL, answers_json TEXT, attempted_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_attempt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_attempt_stage FOREIGN KEY (stage_id) REFERENCES roadmap_stages(id) ON DELETE CASCADE,
  INDEX idx_attempt_user_stage (user_id, stage_id)
);
