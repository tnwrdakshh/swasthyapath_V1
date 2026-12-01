# Build Report 01: Project Foundation

- **Document:** `01_PROJECT_FOUNDATION.md`
- **Project:** SwasthyaPath_V1
- **Specification Reference:** `docs/SwasthyaPath_Project_Specification_V1.md` (Version 1.0)
- **Phase:** Phase 0 — Project Foundation
- **Date:** 2026-11-30
- **Status:** Complete / Verified

---

## 1. Files and Folders Created

The foundational multi-tier project structure has been established:

```text
SwasthyaPath_V1/
├── .env.example
├── .gitignore
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/swasthyapath/
│       │   │   ├── SwasthyaPathApplication.java
│       │   │   ├── config/
│       │   │   │   └── WebConfig.java
│       │   │   ├── common/
│       │   │   │   ├── dto/
│       │   │   │   └── exception/
│       │   │   └── health/
│       │   │       ├── HealthController.java
│       │   │       └── HealthResponse.java
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-dev.yml
│       │       └── db/migration/
│       └── test/
│           ├── java/com/swasthyapath/
│           │   └── SwasthyaPathApplicationTests.java
│           └── resources/
│               └── application-test.yml
├── frontend/
│   ├── .env
│   ├── .env.example
│   ├── .gitignore
│   ├── index.html
│   ├── package.json
│   ├── tsconfig.json
│   ├── tsconfig.app.json
│   ├── tsconfig.node.json
│   ├── vite.config.ts
│   └── src/
│       ├── api/
│       │   ├── apiClient.ts
│       │   └── healthApi.ts
│       ├── components/
│       │   ├── common/
│       │   │   ├── LoadingSpinner.tsx
│       │   │   └── StatusBadge.tsx
│       │   └── layout/
│       │       ├── Footer.tsx
│       │       ├── Header.tsx
│       │       └── MainLayout.tsx
│       ├── pages/
│       │   ├── HealthStatusPage.tsx
│       │   ├── HomePage.tsx
│       │   └── NotFoundPage.tsx
│       ├── routes/
│       │   └── AppRoutes.tsx
│       ├── styles/
│       │   ├── index.css
│       │   └── theme.css
│       ├── types/
│       │   └── api.ts
│       ├── App.tsx
│       └── main.tsx
└── docs/
    └── build-reports/
        └── 01_PROJECT_FOUNDATION.md
```

---

## 2. Technologies and Selected Versions

All dependencies have been explicitly pinned and verified:

| Component | Technology | Version | Purpose |
|---|---|---|---|
| **Backend Runtime** | Java OpenJDK (Temurin) | 21.0.6 LTS | Backend language runtime |
| **Backend Framework**| Spring Boot | 3.4.3 | Modular monolithic web service |
| **Build System** | Apache Maven | 3.9.9 | Dependency resolution and build automation |
| **Web & Validation** | Spring Boot Starters | 3.4.3 | REST controllers, Bean Validation |
| **Actuator** | Spring Boot Actuator | 3.4.3 | Operational health and metrics endpoints |
| **Data Access** | Spring Data JPA / Hibernate | 3.4.3 / 6.6.8 | ORM and persistence abstraction |
| **Database Driver** | PostgreSQL JDBC Driver | 42.7.5 | PostgreSQL client connection |
| **Database Tooling** | Flyway | 10.20.1 | Database schema migrations |
| **API Documentation**| SpringDoc OpenAPI UI | 2.8.5 | Swagger UI / OpenAPI 3.1 contract |
| **Testing Backend** | JUnit 5, Mockito, H2 | 5.11.4 / 2.3.232 | Isolated unit and integration tests |
| **Frontend Framework**| React | 19.3.1 | UI library |
| **Frontend Language** | TypeScript | 7.0.2 | Typed JavaScript |
| **Frontend Bundler** | Vite | 8.4.0 | Build tool and dev server |
| **Routing** | React Router DOM | 7.2.0 | SPA navigation |
| **HTTP Client** | Fetch API (Typed Wrapper) | Native | Modular client with proxy support |

---

## 3. Configuration Decisions

1. **Environment-Driven Configuration:**
   - Spring Boot utilizes `application.yml` for base definitions (actuator, OpenAPI, logging) and `application-dev.yml` for database and profile-specific settings.
   - Database credentials (`DB_URL`, `DB_USER`, `DB_PASSWORD`) are resolved purely from environment variables without hardcoded secrets.
   - Pinned `spring.jpa.database-platform: org.hibernate.dialect.PostgreSQLDialect` to eliminate premature metadata queries on unauthenticated database instances.
   - Configured HikariCP `initialization-fail-timeout: -1` in dev profile, permitting non-blocking application boot for health verification before database credentials are supplied.
2. **Standard API Structure:**
   - API endpoints standard prefix: `/api/v1/...`.
   - Dedicated health endpoint: `/api/v1/health` returning structured JSON (`status`, `application`, `version`, `environment`, `timestamp`).
   - Actuator endpoints exposed at `/actuator/health` and `/actuator/info`.
3. **Frontend Architecture:**
   - Vite dev server configured with a reverse proxy for `/api` routing to `http://localhost:8080`, allowing seamless local development without CORS complications.
   - Shared CSS theme variables in `theme.css` specifying accessible typography, brand colors, and status indicators.
   - Structured client architecture (`api`, `components/layout`, `components/common`, `pages`, `routes`, `types`, `styles`).

---

## 4. Commands Used

1. **Backend Build & Test:**
   ```powershell
   mvn -f backend/pom.xml clean compile
   mvn -f backend/pom.xml test
   mvn -f backend/pom.xml package -DskipTests
   ```
2. **Backend Execution:**
   ```powershell
   java -jar backend/target/swasthyapath-backend-1.0.0-SNAPSHOT.jar
   ```
3. **Frontend Build & Execution:**
   ```powershell
   npm install (in frontend/)
   npm install react-router-dom (in frontend/)
   npm run build (in frontend/)
   npm run dev -- --host (in frontend/)
   ```
4. **Verification Requests:**
   ```powershell
   Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health"
   Invoke-WebRequest -Uri "http://localhost:8080/actuator/health"
   Invoke-RestMethod -Uri "http://localhost:8080/api-docs"
   Invoke-WebRequest -Uri "http://localhost:5173"
   Invoke-RestMethod -Uri "http://localhost:5173/api/v1/health"
   ```

---

## 5. Build Results

- **Backend Maven Build:**
  - Status: `[INFO] BUILD SUCCESS`
  - Total compile time: 1 min 14 sec (including initial artifact downloads), subsequent packaging: 4.0 sec.
- **Frontend Vite Build:**
  - Status: `✓ built in 2.94s`
  - Output bundle: `dist/index.html` (0.45 kB), `dist/assets/index.css` (2.11 kB), `dist/assets/index.js` (267.50 kB).
  - TypeScript validation: 0 errors.

---

## 6. Test Results

- **JUnit 5 / Spring Boot Tests:**
  - Class: `com.swasthyapath.SwasthyaPathApplicationTests`
  - Status: `[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`
  - Verifications:
    1. Spring application context loads successfully (`contextLoads`).
    2. Health controller returns status `UP` and application name `swasthyapath-backend` (`healthEndpointReturnsUp`).
- **Live Runtime Verification:**
  - Spring Boot Tomcat server started on port `8080` in 10.03 seconds.
  - `/api/v1/health` responded with HTTP 200:
    ```json
    {
      "status": "UP",
      "application": "swasthyapath-backend",
      "version": "1.0.0",
      "environment": "dev",
      "timestamp": "2026-11-29T20:56:57.260016200Z"
    }
    ```
  - OpenAPI 3.1.0 contract validated at `/api-docs`.
  - Vite dev server started on port `5173`.
  - Vite proxy routing tested: `http://localhost:5173/api/v1/health` successfully proxied to backend with HTTP 200.
- **Database Connectivity Status:**
  - PostgreSQL 18.6 service confirmed running on `localhost:5432`.
  - Actuator `/actuator/health` correctly detected database component status as `DOWN` due to unconfigured PostgreSQL user password (`SCRAM-based authentication required`).
  - **In compliance with verification requirements: Database connectivity is NOT claimed to be verified until developer credentials are provided in `.env`.**

---

## 7. Known Issues & Limitations

1. **PostgreSQL Credentials:** A running PostgreSQL 18 instance is detected on port 5432, but authentication credentials must be configured in `.env` before JPA entities can synchronize against it.
2. **Flyway Migrations:** Disabled for Phase 0 (`FLYWAY_ENABLED=false`) until entity definitions and initial migration scripts are authored in Phase 1 / Phase 2.

---

## 8. Remaining Work

- **Phase 1 — Backend Foundation:** Implement global error handlers, unified API response wrappers, logging filters, and Flyway baseline migration scripts.
- **Phase 2 — Identity & Security:** Implement User and Role entities, Spring Security filter chains, authentication endpoints (`/api/v1/auth`), and token management.
