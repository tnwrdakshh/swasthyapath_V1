# SwasthyaPath (स्वास्थ्यपथ) — V1

**Healthcare Navigation and Patient Coordination Platform**

SwasthyaPath is a healthcare navigation platform engineered to simplify how patients discover, understand, and coordinate healthcare services in India. It aims to reduce unnecessary travel, provide verified provider credentials, and ensure accurate appointment coordination.

> **Important Boundary:** SwasthyaPath is a healthcare access and coordination platform. It does not provide autonomous clinical diagnosis, prescriptions, or emergency triage.

---

## Architecture & Technology Stack

The platform is designed as a **Modular Monolith**:

| Component | Pinned Technology / Version | Role |
|---|---|---|
| **Backend** | Java 21 LTS (Eclipse Adoptium Temurin 21.0.6) | Primary application programming language |
| **Framework** | Spring Boot 3.4.3 | Modular monolithic REST backend |
| **Build Tool** | Apache Maven 3.9.9 | Backend dependency management & build |
| **Database** | PostgreSQL 18.x / 16.x (Port 5432) | Relational database persistence |
| **Database Tooling** | Flyway 10.20.1 | Database schema migrations |
| **API Contract** | SpringDoc OpenAPI 2.8.5 | REST API documentation (`/swagger-ui.html`) |
| **Frontend** | React 19.3.1, TypeScript 7.0.2 | Single-page responsive client |
| **Frontend Bundler**| Vite 8.4.0 | Fast client build tooling |
| **Routing** | React Router DOM 7.2.0 | Client-side routing |

---

## Project Structure

```text
SwasthyaPath_V1/
├── backend/                  # Java + Spring Boot Modular Monolith
│   ├── pom.xml               # Pinned Maven dependencies
│   └── src/
│       ├── main/java/com/swasthyapath/
│       │   ├── SwasthyaPathApplication.java
│       │   ├── identity/     # Auth, JWT, RBAC, Users
│       │   ├── provider/     # Doctor profiles, Specialties, Verification
│       │   ├── clinic/       # Healthcare facilities & associations
│       │   ├── discovery/    # Neutral provider search
│       │   ├── appointment/  # Schedules, Slots, Concurrent booking
│       │   ├── document/     # Owner-restricted patient documents
│       │   ├── notification/ # In-app notifications & external interfaces
│       │   ├── journey/      # Facility location & external map links
│       │   ├── ai/           # Constrained AI integration & safety layer
│       │   ├── security/     # Spring Security & JWT filter
│       │   └── common/       # Unified ApiResponse, exceptions, audit
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-dev.yml
│       │   └── db/migration/ # Flyway V1-V5 migrations
│       └── test/             # Integration & architecture tests
├── frontend/                 # React + TypeScript + Vite Single Page Application
│   ├── package.json
│   ├── vite.config.ts
│   ├── .env.example
│   └── src/
│       ├── api/              # Typed REST client
│       ├── context/          # AuthContext
│       ├── components/       # Layout, Header, Footer, Badges, Alerts
│       ├── pages/            # Patient, Provider, Facility, AI Assistant pages
│       ├── routes/           # AppRoutes & role-based ProtectedRoute
│       └── types/            # TypeScript DTO interfaces
├── ai-service/               # Optional standalone Python FastAPI AI service
│   ├── requirements.txt
│   ├── README.md
│   └── app/main.py
├── docs/                     # Specifications, Trackers, Build Reports
│   ├── SwasthyaPath_Project_Specification_V1.md
│   ├── DEVELOPMENT_TRACKER.md
│   ├── architecture/
│   ├── database/
│   ├── api/
│   ├── security/
│   └── build-reports/
├── .env.example              # Global environment configuration template
├── .gitignore                # Version control exclusions
└── README.md                 # Project documentation
```

---

## Setup & Running Locally

### Prerequisites
1. **JDK 21 LTS** installed and available in `JAVA_HOME` and `PATH`.
2. **Apache Maven 3.9+** in `PATH`.
3. **Node.js (v20+) & npm** in `PATH`.
4. **PostgreSQL** running locally on port `5432`.

### 1. Database Configuration
Copy `.env.example` to `.env`:
```bash
cp .env.example .env
```
Ensure your PostgreSQL instance has a database created:
```sql
CREATE DATABASE swasthyapath_dev;
```
Configure `DB_USER` and `DB_PASSWORD` in your `.env` or system environment.

### 2. Backend Execution
To compile, run tests, and start the Spring Boot server:

```bash
# Navigate to backend directory
cd backend

# Compile and run unit tests
mvn clean test

# Run the Spring Boot application (dev profile by default)
mvn spring-boot:run
```

The backend starts at `http://localhost:8080`.
- Health Endpoint: `http://localhost:8080/api/v1/health`
- Actuator Health: `http://localhost:8080/actuator/health`
- Swagger UI Documentation: `http://localhost:8080/swagger-ui.html`
- OpenAPI Specification: `http://localhost:8080/api-docs`

### 3. Frontend Execution
To install dependencies and start the Vite development server:

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies (if not already installed)
npm install

# Build production bundle
npm run build

# Start local development server with proxy
npm run dev
```

The frontend will be available at `http://localhost:5173`.
Navigate to `http://localhost:5173/health` to verify live client-backend connectivity.

---

## Verification Summary
- **Maven Build:** Cleanly compiles `backend` (`[INFO] BUILD SUCCESS`).
- **Tests:** JUnit 5 unit & integration tests pass with 0 failures (`[INFO] Tests run: 2, Failures: 0`).
- **Frontend Build:** TypeScript + Vite production build passes with 0 errors (`built in ~2.9s`).
