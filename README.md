# VidyaGuide AI – Your Personal AI Career Mentor

VidyaGuide AI is a full-stack AI-powered career development platform built with **React.js**, **Tailwind CSS**, **Spring Boot (Java 17)**, **MySQL 8**, **Apache PDFBox**, **OpenPDF**, and **Google Gemini AI**.

---

## Project Structure

```text
vidyaGuide-AI/
├── backend/                  # Spring Boot REST API (Java 17, Spring Security, JWT, JPA)
│   ├── src/main/java/com/vidyaguide/
│   │   ├── config/           # CORS & Security configuration
│   │   ├── controller/       # REST endpoints for all modules
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── entity/           # JPA Entities mapped to MySQL 8 tables
│   │   ├── exception/        # Centralized exception handling
│   │   ├── repository/       # Spring Data JPA repositories
│   │   ├── security/         # JWT filter, provider, user details
│   │   └── service/          # Business logic, PDFBox, OpenPDF, Gemini AI
│   ├── src/main/resources/application.properties
│   └── pom.xml
├── frontend/                 # React.js + Vite + Tailwind CSS + Recharts + Axios
│   ├── src/
│   │   ├── api/              # Axios client with JWT interceptor
│   │   ├── components/       # ProtectedRoute, AppLayout sidebar shell
│   │   ├── context/          # AuthContext
│   │   └── pages/            # All 13 application pages
│   └── package.json
├── database/
│   └── schema.sql            # Complete MySQL 8 schema & seed skills
└── README.md
```

---

## Core Modules & Pages

1. **Landing Page** (`/`) — Platform overview and live Spring Boot + MySQL connectivity check.
2. **Registration & Login** (`/register`, `/login`) — BCrypt password hashing & JWT authentication.
3. **Personalized Dashboard** (`/dashboard`) — KPI cards, Recharts visualizations, strengths/weaknesses, missing skills, weekly learning goals, recent activity, and quick actions.
4. **Professional Profile Builder** (`/profile`) — Contact details, career objective, education, technical skills (with proficiency & catalog), projects, internships/work experience, certifications, soft skills, achievements, and automatic completion percentage.
5. **AI Resume Builder** (`/resume-builder`) — Auto-generate from profile, 3 ATS-friendly templates (`EXECUTIVE_NAVY`, `MODERN_INDIGO`, `CLASSIC_ATS`), live editing, live preview, optional Gemini AI summary polish, and OpenPDF download.
6. **AI Resume Analyzer** (`/resume-analyzer`) — Upload PDF resumes (max 5MB), extract text via Apache PDFBox, analyze via Google Gemini AI with transparent scoring criteria, strengths/weaknesses, missing sections, truth-preserving bullet rewrites, and saved report history.
7. **Career Goals** (`/career-goals`) — 9 preset career tracks + custom career goals.
8. **AI Skill Gap Analyzer** (`/skill-gap`) — Compares profile skills vs target role, prioritizes missing skills (`BEGINNER`/`INTERMEDIATE`/`ADVANCED`) with learning order, project ideas, and Recharts coverage visualizations.
9. **Personalized AI Career Roadmap** (`/career-roadmap`) — Phased weekly milestones, technologies, practical projects, coding practice, interview focus, and interactive milestone status tracking (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
10. **Career Progress Tracker** (`/progress`) — Completed vs pending milestones, completion progress, skill distribution charts, full activity history, and one-click recommendation regeneration.
11. **AI Career Mentor** (`/mentor`) — Context-aware chatbot powered by Gemini AI with persistent MySQL chat history.
12. **Settings** (`/settings`) — Account summary and password update.

---

## Windows Setup & Run Guide

### Prerequisites
- **Java 17+** (`java -version`)
- **Apache Maven 3.9+** (or Maven wrapper distribution)
- **Node.js 18+ & npm** (`node -v`, `npm -v`)
- **MySQL Server 8.0** running on `localhost:3306`
- **Google Gemini API Key** from Google AI Studio

### Step 1: Initialize MySQL Database
Open PowerShell and run:
```powershell
mysql -u root -p < d:\Projects\vidyaGuide-AI\database\schema.sql
```
Verify tables:
```powershell
mysql -u root -p -D vidyaguide_db -e "SHOW TABLES;"
```

### Step 2: Configure Environment Variables & Run Spring Boot Backend
In PowerShell:
```powershell
cd d:\Projects\vidyaGuide-AI\backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:GEMINI_API_KEY="your_google_gemini_api_key"
$env:JWT_SECRET="YourLongSecretKeyAtLeast32CharactersLongForHS256!"

mvn spring-boot:run
```
> If `mvn` is not on your global PATH, invoke your local Maven `mvn.cmd` (for example, `C:\Users\<USER>\.m2\wrapper\dists\apache-maven-3.9.16\...\bin\mvn.cmd spring-boot:run`).

Verify backend health at `http://localhost:8080/api/health`.

### Step 3: Run React Frontend
Open a second PowerShell window:
```powershell
cd d:\Projects\vidyaGuide-AI\frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## REST API Reference

### Health
- `GET /api/health` — Returns backend status, MySQL connectivity, and Gemini configuration flag.

### Authentication (`/api/auth`)
- `POST /api/auth/register` — Register new user and initialize profile.
- `POST /api/auth/login` — Authenticate and receive JWT token.
- `POST /api/auth/logout` — Logout endpoint.
- `GET /api/auth/me` — Get current authenticated user summary.
- `PUT /api/auth/password` — Change account password.

### Profile Builder (`/api/profile`)
- `GET /api/profile` — Get full profile (basic info, education, skills, projects, certifications, experience).
- `PUT /api/profile/basic` — Update basic contact, objective, soft skills, achievements, interests.
- `GET /api/profile/skills/catalog` — List seeded skills catalog.
- `POST /api/profile/skills` | `DELETE /api/profile/skills/{id}`
- `POST /api/profile/education` | `PUT /api/profile/education/{id}` | `DELETE /api/profile/education/{id}`
- `POST /api/profile/projects` | `PUT /api/profile/projects/{id}` | `DELETE /api/profile/projects/{id}`
- `POST /api/profile/certifications` | `PUT /api/profile/certifications/{id}` | `DELETE /api/profile/certifications/{id}`
- `POST /api/profile/experience` | `PUT /api/profile/experience/{id}` | `DELETE /api/profile/experience/{id}`

### Resume Builder (`/api/resumes`)
- `GET /api/resumes` — List user resumes.
- `GET /api/resumes/{id}` — Get resume details.
- `POST /api/resumes/generate-from-profile` — Generate resume from profile data.
- `POST /api/resumes` | `PUT /api/resumes/{id}` | `DELETE /api/resumes/{id}`
- `POST /api/resumes/{id}/ai-polish` — Enhance summary via Gemini AI.
- `GET /api/resumes/{id}/pdf` — Download ATS-friendly PDF via OpenPDF.

### Resume Analyzer (`/api/resume-analyzer`)
- `POST /api/resume-analyzer/analyze` (`multipart/form-data`: `file`, `targetRole`) — Extract PDF text with Apache PDFBox and analyze via Gemini AI.
- `GET /api/resume-analyzer/history` — List saved analysis reports.
- `GET /api/resume-analyzer/{id}` | `DELETE /api/resume-analyzer/{id}`

### Career Goals & Skill Gap (`/api/career-goals`)
- `GET /api/career-goals` — List career goals.
- `POST /api/career-goals` — Create/set active career goal (preset or custom).
- `PUT /api/career-goals/{id}/activate` — Switch active goal.
- `DELETE /api/career-goals/{id}`
- `POST /api/career-goals/analyze-skill-gap` — Run Gemini AI skill gap analysis.

### Career Roadmap (`/api/roadmaps`)
- `GET /api/roadmaps` — List career roadmaps.
- `POST /api/roadmaps/generate` — Generate phased Gemini AI roadmap & weekly milestones.
- `PATCH /api/roadmaps/milestones/{milestoneId}/status` — Update milestone status (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
- `DELETE /api/roadmaps/{id}`

### Dashboard & AI Career Mentor
- `GET /api/dashboard` — Aggregated KPIs, charts, strengths/weaknesses, missing skills, weekly goals, and activity log.
- `GET /api/mentor/history?sessionId=default` — Retrieve chat history.
- `POST /api/mentor/chat` — Send message to personalized Gemini AI career mentor.
- `DELETE /api/mentor/history?sessionId=default` — Clear chat session.
