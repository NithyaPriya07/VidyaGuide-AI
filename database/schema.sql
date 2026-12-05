-- ============================================================================
-- VidyaGuide AI - Personal AI Career Mentor
-- MySQL 8 Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS vidyaguide_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vidyaguide_db;

-- 1. Users (Authentication & Core Identity)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- 2. User Profiles (Professional Identity & Summary)
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    full_name VARCHAR(150),
    email VARCHAR(180),
    phone VARCHAR(40),
    location VARCHAR(150),
    linkedin_url VARCHAR(255),
    github_url VARCHAR(255),
    portfolio_url VARCHAR(255),
    headline VARCHAR(255),
    career_objective TEXT,
    target_job_role VARCHAR(150),
    experience_level VARCHAR(50) DEFAULT 'FRESHER',
    soft_skills TEXT,
    achievements TEXT,
    career_interests TEXT,
    profile_completion INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_profile_user_id (user_id)
) ENGINE=InnoDB;

-- 3. Education
CREATE TABLE IF NOT EXISTS education (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    institution VARCHAR(200) NOT NULL,
    degree VARCHAR(150) NOT NULL,
    field_of_study VARCHAR(150),
    start_year VARCHAR(20),
    end_year VARCHAR(20),
    grade VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_education_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_education_user_id (user_id)
) ENGINE=InnoDB;

-- 4. Master Skills Catalog
CREATE TABLE IF NOT EXISTS skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    category VARCHAR(80) NOT NULL DEFAULT 'TECHNICAL',
    description VARCHAR(255),
    INDEX idx_skills_name (name),
    INDEX idx_skills_category (category)
) ENGINE=InnoDB;

-- 5. User Skills (Many-to-Many with Proficiency)
CREATE TABLE IF NOT EXISTS user_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    proficiency VARCHAR(30) NOT NULL DEFAULT 'INTERMEDIATE',
    years_of_experience DECIMAL(4,1) DEFAULT 0.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_skills_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_skill (user_id, skill_id),
    INDEX idx_user_skills_user_id (user_id)
) ENGINE=InnoDB;

-- 6. Projects
CREATE TABLE IF NOT EXISTS projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    tech_stack VARCHAR(300),
    role_title VARCHAR(120),
    project_url VARCHAR(255),
    repo_url VARCHAR(255),
    start_date VARCHAR(30),
    end_date VARCHAR(30),
    description TEXT,
    highlights TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_projects_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_projects_user_id (user_id)
) ENGINE=InnoDB;

-- 7. Certifications
CREATE TABLE IF NOT EXISTS certifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    issuing_organization VARCHAR(180) NOT NULL,
    issue_date VARCHAR(30),
    expiry_date VARCHAR(30),
    credential_id VARCHAR(120),
    credential_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_certifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_certifications_user_id (user_id)
) ENGINE=InnoDB;

-- 8. Experience (Work Experience & Internships)
CREATE TABLE IF NOT EXISTS experience (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL DEFAULT 'WORK',
    company VARCHAR(180) NOT NULL,
    job_title VARCHAR(150) NOT NULL,
    location VARCHAR(120),
    start_date VARCHAR(30),
    end_date VARCHAR(30),
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_experience_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_experience_user_id (user_id)
) ENGINE=InnoDB;

-- 9. Resumes
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    template_name VARCHAR(50) NOT NULL DEFAULT 'EXECUTIVE_NAVY',
    target_role VARCHAR(150),
    summary TEXT,
    content_json LONGTEXT NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resumes_user_id (user_id)
) ENGINE=InnoDB;

-- 10. Resume Analyses (PDFBox + Gemini AI Reports)
CREATE TABLE IF NOT EXISTS resume_analyses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    target_job_role VARCHAR(150),
    extracted_text LONGTEXT,
    overall_score INT NOT NULL DEFAULT 0,
    scoring_criteria_json LONGTEXT,
    strengths_json LONGTEXT,
    weaknesses_json LONGTEXT,
    missing_sections_json LONGTEXT,
    technical_skills_eval TEXT,
    project_eval TEXT,
    job_relevance_eval TEXT,
    recommendations_json LONGTEXT,
    improved_bullets_json LONGTEXT,
    raw_analysis_summary TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resume_analyses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resume_analyses_user_id (user_id)
) ENGINE=InnoDB;

-- 11. Career Goals & Skill Gap Results
CREATE TABLE IF NOT EXISTS career_goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_role VARCHAR(150) NOT NULL,
    is_custom BOOLEAN NOT NULL DEFAULT FALSE,
    current_level VARCHAR(50) DEFAULT 'FRESHER',
    timeline_months INT DEFAULT 6,
    motivation TEXT,
    skill_gap_json LONGTEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_career_goals_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_career_goals_user_id (user_id)
) ENGINE=InnoDB;

-- 12. Career Roadmaps
CREATE TABLE IF NOT EXISTS career_roadmaps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    career_goal_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    target_role VARCHAR(150) NOT NULL,
    estimated_duration VARCHAR(80),
    summary TEXT,
    expected_outcomes_json LONGTEXT,
    interview_prep_json LONGTEXT,
    coding_practice_json LONGTEXT,
    completion_percentage INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_roadmaps_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_roadmaps_goal FOREIGN KEY (career_goal_id) REFERENCES career_goals(id) ON DELETE SET NULL,
    INDEX idx_roadmaps_user_id (user_id)
) ENGINE=InnoDB;

-- 13. Roadmap Milestones
CREATE TABLE IF NOT EXISTS roadmap_milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    roadmap_id BIGINT NOT NULL,
    phase_number INT NOT NULL,
    phase_title VARCHAR(180) NOT NULL,
    week_label VARCHAR(60) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    technologies_json LONGTEXT,
    practical_project TEXT,
    coding_practice TEXT,
    interview_focus TEXT,
    expected_outcome TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    sort_order INT NOT NULL DEFAULT 0,
    completed_at TIMESTAMP NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_milestones_roadmap FOREIGN KEY (roadmap_id) REFERENCES career_roadmaps(id) ON DELETE CASCADE,
    INDEX idx_milestones_roadmap_id (roadmap_id),
    INDEX idx_milestones_status (status)
) ENGINE=InnoDB;

-- 14. Progress Records (Activity History & Skill Growth Snapshots)
CREATE TABLE IF NOT EXISTS progress_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_type VARCHAR(60) NOT NULL,
    title VARCHAR(200) NOT NULL,
    details TEXT,
    metric_value INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_progress_user_id (user_id),
    INDEX idx_progress_created_at (created_at)
) ENGINE=InnoDB;

-- 15. Chat History (AI Career Mentor)
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    session_id VARCHAR(80) NOT NULL,
    sender VARCHAR(20) NOT NULL,
    message LONGTEXT NOT NULL,
    topic VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_chat_user_session (user_id, session_id),
    INDEX idx_chat_created_at (created_at)
) ENGINE=InnoDB;

-- Seed common technical skills catalog
INSERT IGNORE INTO skills (name, category, description) VALUES
('Java', 'PROGRAMMING', 'Object-oriented programming language'),
('Spring Boot', 'FRAMEWORK', 'Java enterprise web and microservices framework'),
('Python', 'PROGRAMMING', 'General-purpose and data science language'),
('JavaScript', 'PROGRAMMING', 'Core web programming language'),
('TypeScript', 'PROGRAMMING', 'Typed superset of JavaScript'),
('React.js', 'FRAMEWORK', 'Frontend UI library'),
('HTML5', 'FRONTEND', 'Semantic web markup'),
('CSS3', 'FRONTEND', 'Styling and responsive layouts'),
('Tailwind CSS', 'FRONTEND', 'Utility-first CSS framework'),
('MySQL', 'DATABASE', 'Relational database management system'),
('PostgreSQL', 'DATABASE', 'Advanced open-source relational database'),
('Docker', 'DEVOPS', 'Containerization platform'),
('Kubernetes', 'DEVOPS', 'Container orchestration'),
('AWS', 'CLOUD', 'Amazon Web Services cloud platform'),
('Git', 'TOOLS', 'Distributed version control'),
('REST APIs', 'BACKEND', 'RESTful web service design'),
('Spring Security', 'SECURITY', 'Authentication and authorization framework'),
('JWT', 'SECURITY', 'JSON Web Token authentication'),
('Machine Learning', 'DATA_AI', 'Supervised and unsupervised learning'),
('Deep Learning', 'DATA_AI', 'Neural networks and deep architectures'),
('SQL', 'DATABASE', 'Structured Query Language'),
('Figma', 'DESIGN', 'UI/UX design and prototyping'),
('Cybersecurity Fundamentals', 'SECURITY', 'Network and application security basics'),
('Data Structures & Algorithms', 'CS_CORE', 'Core problem solving and algorithmic efficiency');
