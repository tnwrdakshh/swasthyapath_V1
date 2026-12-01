# SwasthyaPath V1 — Setup and Launch Guide

**Document Version:** 1.0  
**Project:** SwasthyaPath_V1 (Healthcare Navigation and Patient Coordination Platform)  
**Target Environment:** Local Development & Prototype Evaluation (Windows PowerShell / Linux / macOS)

> **Important Prototype Notice:** SwasthyaPath_V1 is an early-stage technical prototype. Use **synthetic/demo data only**. Do not enter real patient data, production credentials, or treat the platform as a diagnostic or clinical decision-making system.

---

## Table of Contents

- [A. Project Overview](#a-project-overview)
- [B. Prerequisites](#b-prerequisites)
- [C. Clone the Repository](#c-clone-the-repository)
- [D. Environment Configuration](#d-environment-configuration)
- [E. Database Setup](#e-database-setup)
- [F. Backend Setup and Launch](#f-backend-setup-and-launch)
- [G. Frontend Setup and Launch](#g-frontend-setup-and-launch)
- [H. AI Service (Optional)](#h-ai-service-optional)
- [I. Complete Application Startup Sequence](#i-complete-application-startup-sequence)
- [J. Testing and Verification](#j-testing-and-verification)
- [K. Troubleshooting](#k-troubleshooting)
- [L. Developer Workflow](#l-developer-workflow)
- [M. Security and Responsible Development](#m-security-and-responsible-development)
- [N. Quick-Start Reference Checklist](#n-quick-start-reference-checklist)

---

## A. Project Overview

### What SwasthyaPath Does
**SwasthyaPath** is a healthcare navigation and patient coordination platform designed to help patients discover verified healthcare providers and facilities, check genuine schedule availability, book and manage appointments without double-booking, organize medical documents, receive in-app notifications, and plan facility travel.

### Main Application Components
1. **Backend (`backend/`)**: Java 21 + Spring Boot 3.4.3 **Modular Monolith** serving `/api/v1/**` REST endpoints and acting as the single source of truth.
2. **Frontend (`frontend/`)**: React 19.3.1 + TypeScript 7.0.2 + Vite 8.4.0 Single Page Application (SPA) with role-aware portals for Patients, Providers (`DOCTOR`), and Facility Administrators (`CLINIC_ADMIN`, `HOSPITAL_ADMIN`).
3. **Database (PostgreSQL)**: Relational persistence managed by **Flyway 10.20.1** migrations (`V1` through `V5`).
4. **AI Service (`ai-service/`, Optional)**: Standalone Python FastAPI microservice providing constrained query structuring and specialty explanations with zero direct database access.

### Architecture Overview
```text
React Frontend (http://localhost:5173)
   ├── /api/* proxy ──▶ Spring Boot Backend (http://localhost:8080/api/v1)
   │                       ├── PostgreSQL (localhost:5432, Flyway V1–V5)
   │                       ├── Local Document Storage (./storage/documents)
   │                       └── Optional HTTP ──▶ FastAPI AI Service (http://localhost:8090)
```

### Repository Directory Structure
```text
SwasthyaPath_V1/
├── backend/                     # Java 21 + Spring Boot 3.4.3 Modular Monolith
│   ├── pom.xml                  # Pinned Maven dependencies
│   └── src/
│       ├── main/java/com/swasthyapath/
│       │   ├── identity/        # Auth, JWT, BCrypt, RBAC, Admin user management
│       │   ├── provider/        # Provider profiles, specialties, verification
│       │   ├── clinic/          # Healthcare facilities & provider associations
│       │   ├── discovery/       # Neutral, non-sponsored provider search
│       │   ├── appointment/     # Schedules, slots, pessimistic-lock booking
│       │   ├── document/        # Owner-restricted patient document storage
│       │   ├── notification/    # In-app notifications & external channel interfaces
│       │   ├── journey/         # Facility location & external map links
│       │   ├── ai/              # Safety validator, HTTP client & fallback logic
│       │   ├── security/        # Spring Security & JWT filter
│       │   └── common/          # ApiResponse, ApiErrorResponse, AuditService
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-dev.yml
│       │   └── db/migration/    # Flyway V1–V5 SQL migrations
│       └── test/                # JUnit 5 + MockMvc integration & architecture tests
├── frontend/                    # React + TypeScript + Vite SPA
│   ├── package.json
│   ├── vite.config.ts           # Dev server on port 5173, proxies /api -> 8080
│   ├── .env.example
│   └── src/
├── ai-service/                  # Optional standalone Python FastAPI AI service
│   ├── requirements.txt
│   ├── README.md
│   └── app/main.py
├── docs/
│   ├── SwasthyaPath_Project_Specification_V1.md
│   ├── DEVELOPMENT_TRACKER.md
│   ├── architecture/
│   ├── database/
│   ├── api/
│   ├── security/
│   ├── guides/                  # Setup and Launch Guide (MD & PDF)
│   └── build-reports/           # Phase 00–10 reports
├── .env.example                 # Root environment variable template
├── .gitignore
└── README.md
```

---

## B. Prerequisites

Ensure the following software is installed and available on your system `PATH`:

| Tool | Required / Tested Version | Purpose |
|---|---|---|
| **Git** | `2.54.0` (or `2.40+`) | Source control |
| **Java JDK** | **Java 21 LTS** (tested with Eclipse Adoptium Temurin `21.0.6+7`) | Backend compilation and runtime |
| **Apache Maven** | `3.9.9` (or `3.9+`) | Backend build & test runner *(no `mvnw` wrapper is included)* |
| **Node.js & npm** | Node.js `v20+` (tested `v24.21.0`), npm `11.19.0` | Frontend build, lint, and Vite dev server |
| **PostgreSQL** | `16.x` or `18.x` on port `5432` | Live backend database *(offline tests use H2)* |
| **Python** *(Optional)* | `3.11+` | Required **only** if running the optional `ai-service/` |
| **Docker** | *Not used* | No `Dockerfile` or `docker-compose.yml` is present in the repository |

### Verify Installed Versions
**Windows (PowerShell):**
```powershell
git --version
java -version
mvn -version
node --version
npm --version
psql --version
```

**Linux / macOS (Bash):**
```bash
git --version
java -version
mvn -version
node --version
npm --version
psql --version
```

> **Note for Portable JDK / Maven on Windows:** If `java` or `mvn` is not in your global `PATH`, set `JAVA_HOME` and prepend both `bin` directories in your PowerShell session before running Maven commands:

```powershell
$env:JAVA_HOME = "C:\Path\To\jdk-21"
$env:PATH = "C:\Path\To\apache-maven-3.9.9\bin;$env:JAVA_HOME\bin;$env:PATH"
```

---

## C. Clone the Repository

### Fresh Developer Setup
```bash
git clone <repository-url> SwasthyaPath_V1
cd SwasthyaPath_V1
```

### Updating an Existing Local Clone
```bash
git pull origin <default-branch>
```
> **Branch Note:** Check your active branch with `git branch`. In the initial repository state, the local branch is `master` (or `main` depending on your remote configuration).

---

## D. Environment Configuration

SwasthyaPath uses environment variables for database credentials, JWT signing secrets, CORS origins, and optional AI integration. **Never commit `.env` files or real secrets to Git.**

### 1. Create Environment Files
Copy the provided templates:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
Copy-Item frontend\.env.example frontend\.env
```

**Linux / macOS (Bash):**
```bash
cp .env.example .env
cp frontend/.env.example frontend/.env
```

### 2. Mandatory vs. Optional Variables

#### Mandatory for Live Backend + PostgreSQL (`dev` profile)
| Variable | Default in `application-dev.yml` | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `swasthyapath_dev` | Target database name |
| `DB_USER` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | *(empty)* | **Must be set** to your local PostgreSQL password |
| `FLYWAY_ENABLED` | `false` | **Set to `true`** once PostgreSQL is ready so migrations V1–V5 run |
| `JWT_SECRET` | Dev fallback in `application.yml` | Override with a 256-bit+ random secret outside local dev |

#### Mandatory for Frontend (`frontend/.env`)
| Variable | Default in `frontend/.env.example` | Description |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8080/api/v1` | Backend API base URL (or `/api/v1` when using Vite's `/api` proxy) |
| `VITE_APP_TITLE` | `SwasthyaPath` | Application title |
| `VITE_APP_ENV` | `development` | Environment label |

#### Optional Variables
| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | Spring Boot HTTP port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Allowed frontend origins |
| `JWT_ACCESS_EXPIRATION_SECONDS` | `900` | Access token TTL (15 minutes) |
| `JWT_REFRESH_EXPIRATION_SECONDS` | `604800` | Refresh token TTL (7 days) |
| `AI_SERVICE_ENABLED` | `false` | Set `true` only if running `ai-service/` |
| `AI_SERVICE_BASE_URL` | `http://localhost:8090` | URL of the Python FastAPI AI service |
| `AI_SERVICE_API_KEY` | *(empty)* | Shared key sent via `X-AI-API-Key` header |
| `AI_SERVICE_TIMEOUT_MS` | `3000` | HTTP client timeout for AI calls |

> **Warning:** `backend/src/main/resources/application-dev.yml` sets `flyway.enabled: ${FLYWAY_ENABLED:false}` and `initialization-fail-timeout: -1` so the application can start even before DB credentials are supplied. To actually connect and run migrations against PostgreSQL, you **must** export `DB_PASSWORD` and `FLYWAY_ENABLED=true`.

---

## E. Database Setup

SwasthyaPath uses **PostgreSQL** and manages all 18 tables automatically through **Flyway** (`backend/src/main/resources/db/migration/`). **Do not create tables manually.**

### 1. Start PostgreSQL
Ensure your local PostgreSQL service is running on port `5432`:
- **Windows:** Open *Services* (`services.msc`) and verify `postgresql-x64-16` (or `18`) is **Running**.
- **Linux:** `sudo systemctl start postgresql`
- **macOS (Homebrew):** `brew services start postgresql@16`

### 2. Create the Database
Connect with `psql` as the `postgres` superuser and create `swasthyapath_dev`:
```sql
CREATE DATABASE swasthyapath_dev;
```

### 3. Enable Flyway Migrations
Set `DB_USER`, `DB_PASSWORD`, and `FLYWAY_ENABLED=true` in your shell or `.env` before starting Spring Boot. On startup, Flyway executes:
1. `V1__initial_infrastructure.sql` (`audit_logs`)
2. `V2__identity_schema.sql` (`users`, `roles` with 5 roles, `user_roles`, `refresh_tokens`)
3. `V3__provider_facility_schema.sql` (`specialties` with 12 clinical specialties, `healthcare_facilities`, `provider_profiles`, `provider_qualifications`, `provider_registrations`, `provider_specialties`, `provider_facilities`)
4. `V4__appointment_schema.sql` (`provider_schedules`, `provider_date_availabilities`, `provider_blocked_dates`, `appointment_slots`, `appointments`, `appointment_status_history`)
5. `V5__supporting_modules_schema.sql` (`patient_documents`, `notifications`)

### 4. Verify Database Initialization
In `psql` connected to `swasthyapath_dev`:
```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
```
Confirm versions `1` through `5` show `success = t`.

---

## F. Backend Setup and Launch

### 1. Build and Run Automated Tests (Offline H2 Mode)
The backend test suite uses the `test` profile (`backend/src/test/resources/application-test.yml`), which runs Flyway V1–V5 against an in-memory H2 database in PostgreSQL compatibility mode.

**Windows (PowerShell):**
```powershell
mvn -f backend/pom.xml clean test
```

**Linux / macOS (Bash):**
```bash
mvn -f backend/pom.xml clean test
```
Expected result: `Tests run: 28, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### 2. Start the Spring Boot Server (Live `dev` Profile)
Export your database variables and launch Spring Boot:

**Windows (PowerShell):**
```powershell
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "your_secure_password_here"
$env:FLYWAY_ENABLED = "true"
mvn -f backend/pom.xml spring-boot:run
```

**Linux / macOS (Bash):**
```bash
export DB_USER=postgres
export DB_PASSWORD=your_secure_password_here
export FLYWAY_ENABLED=true
mvn -f backend/pom.xml spring-boot:run
```

### 3. Expected Startup Output & Endpoints
- Server starts on port **`8080`**: `Started SwasthyaPathApplication in ... seconds`
- **Health Check:** `http://localhost:8080/api/v1/health`
- **Actuator Health:** `http://localhost:8080/actuator/health`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3.1 JSON:** `http://localhost:8080/api-docs`

### 4. Stopping the Backend
Press `Ctrl + C` in the terminal running `mvn spring-boot:run`.

---

## G. Frontend Setup and Launch

### 1. Install Dependencies
```bash
npm --prefix frontend install
```

### 2. Build and Lint
No standalone unit/E2E test runner (Vitest/Playwright) is configured in `frontend/package.json`. Verify TypeScript compilation, bundling, and linting with:
```bash
npm --prefix frontend run build
npm --prefix frontend run lint
```
Expected result: `tsc -b && vite build` succeeds (`dist/` generated, 0 TypeScript errors) and `oxlint` reports `0 errors`.

### 3. Start the Vite Development Server
```bash
npm --prefix frontend run dev
```
- **Local URL:** `http://localhost:5173`
- **API Proxy:** `frontend/vite.config.ts` proxies `/api/*` requests to `http://localhost:8080` when `VITE_API_BASE_URL` is `/api/v1`, or the browser calls `http://localhost:8080/api/v1` directly with CORS enabled.

### 4. Stopping the Frontend
Press `Ctrl + C` in the terminal running `npm --prefix frontend run dev`.

---

## H. AI Service (Optional)

The `ai-service/` directory contains a **standalone, optional** Python FastAPI service (`ai-service/app/main.py`).

### Is It Mandatory?
**No.** When `AI_SERVICE_ENABLED=false` (the default) or when the AI service is unreachable, SwasthyaPath continues to operate normally. The Spring Boot backend falls back to deterministic database search (`DISABLED_BACKEND_FALLBACK` / `AI_UNAVAILABLE_FALLBACK`) and official specialty descriptions.

### Setup and Launch (When Python 3.11+ Is Available)
```bash
cd ai-service
python -m venv .venv
# Windows: .venv\Scripts\activate  |  Linux/macOS: source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8090
```
To connect the Spring Boot backend to the running AI service, set:
```powershell
$env:AI_SERVICE_ENABLED = "true"
$env:AI_SERVICE_BASE_URL = "http://localhost:8090"
```

---

## I. Complete Application Startup Sequence

Start the services in the following order using separate terminals:

### Terminal 1 — PostgreSQL
Verify PostgreSQL is running on port `5432` and database `swasthyapath_dev` exists.

### Terminal 2 — Spring Boot Backend (Port 8080)
```powershell
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "your_secure_password_here"
$env:FLYWAY_ENABLED = "true"
mvn -f backend/pom.xml spring-boot:run
```

### Terminal 3 — React Frontend (Port 5173)
```powershell
npm --prefix frontend run dev
```

### Terminal 4 — Optional AI Service (Port 8090)
```powershell
cd ai-service
uvicorn app.main:app --host 0.0.0.0 --port 8090
```

Once Terminals 2 and 3 are running, open **`http://localhost:5173`** in your browser.

---

## J. Testing and Verification

### 1. Automated Verification
| Suite | Command | What It Verifies |
|---|---|---|
| **Backend Integration & Architecture Suite** | `mvn -f backend/pom.xml clean test` | 28 tests covering Flyway V1–V5 migrations, health/OpenAPI, JWT auth & RBAC, privilege escalation prevention, provider/facility lifecycle, cross-facility `403` isolation, concurrent slot booking (`PESSIMISTIC_WRITE`), document ownership, notifications, journey URLs, and AI safety/fallbacks. |
| **Frontend Build & Lint** | `npm --prefix frontend run build` and `npm --prefix frontend run lint` | Strict TypeScript (`tsc -b`), Vite bundling, and `oxlint` static checks. |

### 2. Manual End-to-End Verification
1. **Backend Health & OpenAPI:** Open `http://localhost:8080/api/v1/health` (expect `status: "UP"`) and `http://localhost:8080/swagger-ui.html`.
2. **Frontend Loading:** Open `http://localhost:5173` and confirm the SwasthyaPath landing page renders.
3. **Patient Registration & Login:** Register a `PATIENT` at `/register`, then confirm redirect to `/dashboard`.
4. **Specialty & Provider Discovery:** Visit `/specialties` (12 seeded specialties) and `/providers` (filter by specialty, city, or verification status).
5. **Doctor Profile & Availability (Provider Portal):** Register a `DOCTOR` at `/register` (note: self-registration allows `PATIENT` and `DOCTOR`, not admin roles). Open `/provider/dashboard`, create a profile (`PENDING`), and add a weekly schedule.
6. **Admin Verification:** Use Swagger UI (`/swagger-ui.html`) or `curl` as a `PLATFORM_ADMIN` to call `PATCH /api/v1/providers/{id}/verification` with `VERIFIED` (providers cannot self-verify).
7. **Appointment Booking & Cancellation:** As a `PATIENT`, open `/booking/{providerId}`, select a facility, date, and available slot, confirm booking, and verify the appointment appears in `/appointments` (`CONFIRMED`). Test cancellation with a reason and verify the slot becomes available again.
8. **Facility Portal:** Log in as a `CLINIC_ADMIN` or `HOSPITAL_ADMIN` (assigned by `PLATFORM_ADMIN`) and open `/facility/dashboard` to manage permitted facilities, associate providers, configure schedules, and view facility appointments.

---

## K. Troubleshooting

| Symptom | Likely Cause | Resolution |
|---|---|---|
| **`mvn` or `java` not recognized** | JDK 21 or Maven 3.9+ not in `PATH` | Set `JAVA_HOME` to JDK 21 and add `%JAVA_HOME%\bin` and Maven `bin` to `PATH`. |
| **Unsupported class file major version** | Older JDK (e.g., Java 11/17) active | Switch `JAVA_HOME` to **Java 21 LTS**. |
| **PostgreSQL connection / auth failure** | Wrong `DB_PASSWORD` or PostgreSQL stopped | Start PostgreSQL service on port `5432`, verify `swasthyapath_dev` exists, and set `DB_USER` / `DB_PASSWORD`. |
| **Tables missing on `dev` startup** | `FLYWAY_ENABLED` is `false` | Set `FLYWAY_ENABLED=true` and restart the backend. |
| **Flyway checksum / validation error** | Modified migration file after run | On a local dev DB only, recreate `swasthyapath_dev` or run `mvn -f backend/pom.xml flyway:clean` if enabled. |
| **Port `8080` or `5173` already in use** | Another local server is bound to the port | Stop the conflicting process or set `SERVER_PORT=8081` (and update `VITE_API_BASE_URL`). |
| **CORS error in browser** | Frontend origin not in `CORS_ALLOWED_ORIGINS` | Set `CORS_ALLOWED_ORIGINS=http://localhost:5173` in `.env` or use the Vite `/api` proxy. |
| **`401 Unauthorized` / `403 Forbidden`** | Missing/expired JWT or insufficient role | Log in again; verify the endpoint's required role (`PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`). |
| **AI Search Assistant shows `DISABLED_BACKEND_FALLBACK`** | `AI_SERVICE_ENABLED=false` or `ai-service` stopped | Expected fallback behavior. Start `ai-service` on port `8090` and set `AI_SERVICE_ENABLED=true` if AI structuring is desired. |

---

## L. Developer Workflow

1. **Pull latest changes:** `git pull origin <branch>`
2. **Inspect status:** `git status`
3. **Create a feature branch:** `git checkout -b feat/<short-description>`
4. **Run checks before committing:**
   - Backend: `mvn -f backend/pom.xml clean test`
   - Frontend: `npm --prefix frontend run build` and `npm --prefix frontend run lint`
5. **Commit and push:**

```bash
git add <specific-files>
git commit -m "Describe the change clearly"
git push -u origin feat/<short-description>
```

6. **Protect the repository:** Never commit `.env`, `frontend/.env`, `backend/target/`, `frontend/dist/`, `frontend/node_modules/`, or `storage/documents/` (excluded via `.gitignore`).

---

## M. Security and Responsible Development

- **Synthetic Data Only:** Use only synthetic patient names, test emails, and sample provider/facility records. Never upload or seed real patient data.
- **No Secrets in Git:** Keep database passwords, `JWT_SECRET`, and `AI_SERVICE_API_KEY` out of committed files.
- **Not a Clinical / Diagnostic System:** SwasthyaPath coordinates discovery and appointments; it must never be represented as a medical device, diagnostic tool, or treatment recommender.
- **AI Safety Boundaries:** AI assistance is restricted to search structuring and specialty explanations; it cannot diagnose, prescribe, or modify bookings/credentials.
- **Pre-Production Requirements:** Any real-world healthcare pilot requires an independent security audit, encrypted object storage, `HttpOnly` cookie session hardening, rate limiting, and legal/DPDP Act compliance review.

---

## N. Quick-Start Reference Checklist

- [ ] Install **JDK 21 LTS**, **Maven 3.9+**, **Node.js 20+**, and **PostgreSQL 16+/18+**
- [ ] Clone the repository and `cd SwasthyaPath_V1`
- [ ] Copy `.env.example` to `.env` and `frontend/.env.example` to `frontend/.env`
- [ ] Create PostgreSQL database `swasthyapath_dev`
- [ ] Set `DB_USER`, `DB_PASSWORD`, and `FLYWAY_ENABLED=true`
- [ ] Verify backend tests: `mvn -f backend/pom.xml clean test` (28 passing)
- [ ] Start backend: `mvn -f backend/pom.xml spring-boot:run` (port `8080`)
- [ ] Install & verify frontend: `npm --prefix frontend install && npm --prefix frontend run build`
- [ ] Start frontend: `npm --prefix frontend run dev` (port `5173`)
- [ ] *(Optional)* Start `ai-service/` on port `8090` with `AI_SERVICE_ENABLED=true`
- [ ] Open `http://localhost:5173` and verify `/api/v1/health` and `/swagger-ui.html`
