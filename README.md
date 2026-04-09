# MediConnect

MediConnect is a full-stack healthcare platform that connects patients and doctors through appointment management, telemedicine workflows, and AI-powered health assistance.

This repository contains both the frontend and backend applications, plus deployment and infrastructure configuration.

## Highlights

- AI-assisted health chat and symptom support
- Doctor discovery and appointment booking
- Doctor dashboard and profile management
- JWT-based backend authentication
- Email notification support
- Render-ready backend deployment blueprint

## Monorepo Structure

```text
MediConnect/
|-- src/                    # React + TypeScript frontend source
|-- public/                 # Frontend static assets
|-- backend/                # Spring Boot backend
|   |-- src/main/java/      # Java source
|   |-- src/main/resources/ # Backend config
|   `-- pom.xml             # Maven build file
|-- supabase/               # Supabase functions and config
|-- migrations/             # SQL migrations
|-- render.yaml             # Render service blueprint for backend
`-- package.json            # Frontend scripts and dependencies
```

## Tech Stack

### Frontend

- React 18
- TypeScript
- Vite
- Tailwind CSS
- shadcn/ui + Radix UI
- React Router
- React Query
- Supabase JS

### Backend

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- MySQL
- JWT (jjwt)
- OpenAPI/Swagger

## System Architecture

```mermaid
flowchart LR
	U[Patient or Doctor] --> F[Frontend - React + Vite<br/>Vercel]
	F -->|REST API| B[Backend - Spring Boot<br/>Render]
	B -->|JPA| D[(MySQL Database<br/>Railway)]
	B --> G[Groq API<br/>AI Features]
	B --> R[Resend API<br/>Email Notifications]
```

### Request Flow

1. User interacts with the React frontend.
2. Frontend calls secured backend APIs.
3. Backend validates JWT and business rules.
4. Backend reads/writes data in MySQL.
5. Backend optionally calls Groq for AI and Resend for notifications.
6. Frontend renders the response in real time.

## Prerequisites

- Node.js 18+
- npm (or bun)
- Java 17+
- Maven 3.8+
- MySQL 8+

## Quick Start

### 1. Clone and install frontend dependencies

```bash
git clone <your-repository-url>
cd MediConnect
npm install
```

### 2. Run frontend

```bash
npm run dev
```

Frontend runs on `http://localhost:5173`.

### 3. Configure backend environment

Create a file at `backend/.env` using `backend/.env.example` as reference.

Recommended minimum variables:

```env
PORT=8082
DB_URL=jdbc:mysql://localhost:3306/mediconnect?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&allowMultiQueries=true
DB_USERNAME=root
DB_PASSWORD=your_database_password
CORS_ALLOWED_ORIGINS=http://localhost:5173
JWT_SECRET=replace_with_a_long_random_secret
GROQ_API_KEY=
RESEND_API_KEY=
RESEND_FROM_EMAIL=
RESEND_FROM_NAME=MediConnect
```

Notes:

- `JWT_SECRET` should be a long random secret (32+ chars).
- For production CORS, set `CORS_ALLOWED_ORIGINS` to your frontend domain(s), comma-separated.

### 4. Run backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs on `http://localhost:8082` by default.

Swagger UI is available at:

`http://localhost:8082/swagger-ui/index.html`

## Frontend Scripts

From repository root:

- `npm run dev` - start Vite dev server
- `npm run build` - production build
- `npm run build:dev` - development-mode build
- `npm run lint` - run ESLint
- `npm run preview` - preview production build

## Deployment

Current deployment target layout:

- Frontend: Vercel
- Backend: Render
- Database: Railway

### Environment Separation

- Local development: Vite + Spring Boot + local MySQL.
- Production: Vercel frontend + Render backend + Railway MySQL.
- CORS should only allow trusted frontend origins per environment.

### Backend on Render

This repo includes `render.yaml` configured for `backend/`.

- Build command: `mvn clean package -DskipTests`
- Start command: `java -Dserver.port=$PORT -jar target/mediconnect-backend-1.0.0.jar`

Set these Render environment variables at minimum:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS` (set to your Vercel URL)
- `GROQ_API_KEY` (if AI features enabled)
- `RESEND_API_KEY` and sender details (if email features enabled)

## API Overview

Main backend route groups:

- `/api/auth` - authentication
- `/api/doctors` - doctor discovery and management
- `/api/appointments` - appointment operations
- `/api/ai` - AI chat and symptom endpoints
- `/api/contact` - contact/inquiry endpoints

Use Swagger for complete request/response schemas.

## Security Notes

- Never commit real secrets to source control.
- Keep all keys in runtime environment variables.
- Restrict `CORS_ALLOWED_ORIGINS` in production.
- Rotate `JWT_SECRET` and third-party API keys periodically.

## Troubleshooting

- Frontend fails to call backend: verify backend port and CORS config.
- Backend DB connection issues: verify `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
- 401/403 auth problems: verify JWT secret consistency and token handling.
- Email failures: validate provider API key and sender identity configuration.

## License

This project is provided as-is for educational and development use. Add a formal license file if you plan public distribution.