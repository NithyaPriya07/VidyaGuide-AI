# VidyaGuide AI – Your Personal AI Career Mentor

VidyaGuide AI is a full-stack, AI-powered career development platform designed to help students, freshers, and job seekers plan their careers, build professional resumes, identify skill gaps, and achieve their career goals.

Built using **React.js, Tailwind CSS, Spring Boot (Java 17), MySQL 8, Apache PDFBox, OpenPDF, and Google Gemini AI**, the platform provides personalized career guidance through AI-powered resume analysis, skill gap identification, career roadmaps, and an interactive AI career mentor.

---

## Project Structure

```text
vidyaGuide-AI/
├── backend/                  # Spring Boot REST API
│   ├── src/main/java/com/vidyaguide/
│   │   ├── config/           # CORS & Security configuration
│   │   ├── controller/       # REST API endpoints
│   │   ├── dto/              # Request and Response DTOs
│   │   ├── entity/           # JPA entities
│   │   ├── exception/        # Centralized exception handling
│   │   ├── repository/       # Spring Data JPA repositories
│   │   ├── security/         # JWT authentication components
│   │   └── service/          # Business logic and AI integrations
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── frontend/                 # React.js + Vite application
│   ├── src/
│   │   ├── api/              # Axios client and JWT interceptor
│   │   ├── components/       # Reusable UI components
│   │   ├── context/          # Authentication context
│   │   └── pages/            # Application pages
│   └── package.json
│
├── database/
│   └── schema.sql            # MySQL database schema and seed data
│
└── README.md
```

---

## Core Modules & Features

1. **Landing Page** (`/`) – Introduces the platform and provides a backend and database connectivity check.

2. **Registration & Login** (`/register`, `/login`) – Secure user authentication using BCrypt password hashing and JWT-based authorization.

3. **Personalized Dashboard** (`/dashboard`) – Displays career KPIs, visual analytics, strengths, weaknesses, missing skills, weekly learning goals, recent activity, and quick actions.

4. **Professional Profile Builder** (`/profile`) – Allows users to manage personal details, career objectives, education, technical skills, projects, internships, work experience, certifications, soft skills, achievements, and interests. Includes an automatic profile completion percentage.

5. **AI Resume Builder** (`/resume-builder`) – Generates resumes using profile information, with three ATS-friendly templates:
   - EXECUTIVE_NAVY
   - MODERN_INDIGO
   - CLASSIC_ATS
   
   Includes live editing, resume preview, optional AI-powered summary enhancement, and PDF download.

6. **AI Resume Analyzer** (`/resume-analyzer`) – Uploads PDF resumes (maximum 5 MB), extracts content using Apache PDFBox, and analyzes them using Google Gemini AI. Provides transparent scoring criteria, strengths, weaknesses, missing sections, improved bullet suggestions, and saved analysis history.

7. **Career Goals** (`/career-goals`) – Offers nine preset career tracks and the ability to create custom career goals.

8. **AI Skill Gap Analyzer** (`/skill-gap`) – Compares existing profile skills with the requirements of a target role. Identifies missing skills, assigns proficiency levels (BEGINNER, INTERMEDIATE, ADVANCED), and suggests learning priorities and practical projects.

9. **Personalized AI Career Roadmap** (`/career-roadmap`) – Creates phased career plans with weekly milestones, technologies to learn, practical projects, coding practice, and interview preparation. Users can track milestone statuses.

10. **Career Progress Tracker** (`/progress`) – Tracks completed and pending milestones, learning progress, skill distribution, and activity history.

11. **AI Career Mentor** (`/mentor`) – Provides personalized career guidance through a Gemini-powered chatbot with persistent MySQL chat history.

12. **Settings** (`/settings`) – Displays account information and provides password management.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, JavaScript, Tailwind CSS, Vite |
| UI & Visualization | Recharts |
| API Communication | Axios, REST APIs |
| Backend | Java 17, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL 8, Spring Data JPA, Hibernate |
| AI Integration | Google Gemini AI |
| PDF Processing | Apache PDFBox |
| PDF Generation | OpenPDF |
| Build Tool | Apache Maven |

---

## Windows Setup & Run Guide

### Prerequisites

Install the following before running the project:

- Java 17 or later
- Apache Maven 3.9 or later
- Node.js 18 or later
- npm
- MySQL Server 8.0
- Google Gemini API Key from [Google AI Studio](https://aistudio.google.com/)

Verify the installations:

```powershell
java -version
mvn -version
node -v
npm -v
```

### Step 1: Clone the Repository

```powershell
git clone https://github.com/NithyaPriya07/VidyaGuide-AI.git
cd VidyaGuide-AI
```

### Step 2: Initialize the MySQL Database

Make sure MySQL Server is running.

Execute the database schema:

```powershell
mysql -u root -p < database/schema.sql
```

Verify the database tables:

```powershell
mysql -u root -p -D vidyaguide_db -e "SHOW TABLES;"
```

### Step 3: Configure and Run the Spring Boot Backend

Open PowerShell:

```powershell
cd backend
```

Set the required environment variables:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:GEMINI_API_KEY="your_google_gemini_api_key"
$env:JWT_SECRET="YourLongSecretKeyAtLeast32CharactersLongForHS256!"
```

Run the backend:

```powershell
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

Check backend health:

```text
http://localhost:8080/api/health
```

### Step 4: Run the React Frontend

Open a second PowerShell terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the application in your browser:

```text
http://localhost:5173
```

---

## REST API Reference

### 1. Health

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Checks backend status, database connectivity, and Gemini configuration |

### 2. Authentication – `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/register` | Register a new user |
| POST | `/login` | Authenticate and receive JWT |
| POST | `/logout` | Logout |
| GET | `/me` | Get authenticated user details |
| PUT | `/password` | Update account password |

### 3. Profile Builder – `/api/profile`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Retrieve complete profile |
| PUT | `/basic` | Update personal and professional details |
| GET | `/skills/catalog` | Retrieve available skills |
| POST | `/skills` | Add a skill |
| DELETE | `/skills/{id}` | Delete a skill |
| POST / PUT / DELETE | `/education` and `/education/{id}` | Manage education |
| POST / PUT / DELETE | `/projects` and `/projects/{id}` | Manage projects |
| POST / PUT / DELETE | `/certifications` and `/certifications/{id}` | Manage certifications |
| POST / PUT / DELETE | `/experience` and `/experience/{id}` | Manage experience |

### 4. Resume Builder – `/api/resumes`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | List user resumes |
| GET | `/{id}` | Retrieve resume details |
| POST | `/generate-from-profile` | Generate resume from profile |
| POST | `/` | Create a resume |
| PUT | `/{id}` | Update a resume |
| DELETE | `/{id}` | Delete a resume |
| POST | `/{id}/ai-polish` | Enhance resume summary using Gemini AI |
| GET | `/{id}/pdf` | Download resume as PDF |

### 5. Resume Analyzer – `/api/resume-analyzer`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/analyze` | Analyze uploaded PDF resume using Gemini AI |
| GET | `/history` | Retrieve previous analysis reports |
| GET | `/{id}` | Retrieve a specific analysis report |
| DELETE | `/{id}` | Delete an analysis report |

**Note:** The analyze endpoint accepts `multipart/form-data` with `file` and `targetRole` fields.

### 6. Career Goals & Skill Gap – `/api/career-goals`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Retrieve career goals |
| POST | `/` | Create a preset or custom career goal |
| PUT | `/{id}/activate` | Activate a career goal |
| DELETE | `/{id}` | Delete a career goal |
| POST | `/analyze-skill-gap` | Analyze skill gaps using Gemini AI |

### 7. Career Roadmap – `/api/roadmaps`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Retrieve career roadmaps |
| POST | `/generate` | Generate an AI-powered career roadmap |
| PATCH | `/milestones/{milestoneId}/status` | Update milestone status |
| DELETE | `/{id}` | Delete a roadmap |

Milestone statuses:

- `PENDING`
- `IN_PROGRESS`
- `COMPLETED`

### 8. Dashboard – `/api/dashboard`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Retrieve dashboard KPIs, analytics, strengths, weaknesses, missing skills, weekly goals, and activity history |

### 9. AI Career Mentor – `/api/mentor`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/history?sessionId=default` | Retrieve chat history |
| POST | `/chat` | Send a message to the AI career mentor |
| DELETE | `/history?sessionId=default` | Clear chat history |

---

## Security & Configuration

- User passwords are hashed using BCrypt.
- JWT is used for authenticated API access.
- Protected endpoints require valid authentication.
- Gemini API credentials are configured on the backend and should never be exposed in frontend code.
- Database credentials and JWT secrets should be stored in environment variables.
- Uploaded resume files should be validated before processing.

**Important:** Never commit API keys, database passwords, JWT secrets, or `.env` files to GitHub.

---

## Future Enhancements

- More professional resume templates.
- Additional career tracks and learning resources.
- Advanced interview preparation and mock interviews.
- More detailed career analytics.
- Personalized job recommendations.

---

## Developer

**Sudireddy Nithya Priya**

B.Tech – Computer Science and Engineering

- GitHub: [NithyaPriya07](https://github.com/NithyaPriya07)
- Project Repository: [VidyaGuide AI](https://github.com/NithyaPriya07/VidyaGuide-AI)

---

## License

This project is developed for educational and career development purposes. 
