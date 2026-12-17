# RentEase

Multi-tenant PG, hostel, and rental property management SaaS built on a strict **₹0 MVP budget** using Java 21, Spring Boot, PostgreSQL, React, Vite, Tailwind CSS, shadcn/ui, Recharts, and OpenPDF.

## Repository Structure
- `backend/` — Spring Boot 3.4 modular monolith (`auth`, `organization`, `property`, `room`, `resident`, `allocation`, `rent`, `payment`, `expense`, `maintenance`, `dashboard`, `security`, `common`)
- `frontend/` — React + TypeScript + Vite + Tailwind CSS + shadcn/ui + Recharts
- `docs/` — Product, architecture, database schema, engineering rules, and progress checklist

## Local Development Setup

### Prerequisites
- Java 21+ (`JAVA_HOME` configured)
- Apache Maven 3.9+
- Node.js 20+ & npm
- PostgreSQL 16 (local or Neon free tier)

### Environment Variables
Copy `.env.example` to `.env` and set your PostgreSQL credentials and a 32+ character `JWT_SECRET`.

### Run Backend
```powershell
cd backend
mvn test
mvn spring-boot:run
```
- Health Check: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Run Frontend
```powershell
cd frontend
npm install
npm run dev
```
- App URL: `http://localhost:5173`

## Zero-Cost Demo Deployment Guide
1. **Database (Neon Free Tier)**: Create a PostgreSQL database on Neon and copy its JDBC URL (`jdbc:postgresql://<host>/<db>?sslmode=require`), username, and password.
2. **Backend (Render Free Web Service via Docker)**:
   - Connect your GitHub repo and set **Root Directory** to `backend`.
   - Render detects `backend/Dockerfile`.
   - Set environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (random 64-char hex), `CORS_ALLOWED_ORIGINS` (your Cloudflare Pages URL).
   - Note: Render free instances sleep after 15 minutes of inactivity (~50–60s cold start).
3. **Frontend (Cloudflare Pages)**:
   - Connect your GitHub repo, set **Root Directory** to `frontend`, **Build command** to `npm run build`, and **Output directory** to `dist`.
   - Set `VITE_API_BASE_URL` to `https://<your-render-service>.onrender.com/api`.
