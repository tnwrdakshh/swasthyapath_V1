# SwasthyaPath Development Tracker

## Project Overview
- **Project Name:** SwasthyaPath_V1
- **Domain:** Healthcare Navigation and Patient Coordination Platform
- **Specification Document:** `docs/SwasthyaPath_Project_Specification_V1.md`
- **Specification Version:** 1.0 (Status: Preliminary Product and Technical Specification)
- **Target Deployment:** Controlled prototype with potential single-hospital pilot (India market focus)

---

## Development Phases & Status

| Phase | Phase Name | Status | Description |
|---|---|---|---|
| **Phase 00** | **Project Initialization & Spec Review** | **COMPLETED** | Initial inspection of specifications, repository layout, baseline documentation, and tracking setup. |
| **Phase 0** | **Project Foundation** | **COMPLETED** | Established multi-tier workspace (`backend/`, `frontend/`), Java 21, Spring Boot 3.4.3, Maven 3.9.9, React 19, TypeScript, Vite, routing, layout, health endpoints, environment templates, and verification. |
| **Phase 1** | **Backend Foundation** | **COMPLETED** | Core config, Flyway baseline (`V1__initial_infrastructure.sql`), unified `ApiResponse`/`ApiErrorResponse`, `GlobalExceptionHandler`, `CorrelationIdFilter`, Spring Security foundation, OpenAPI 3.1 config, and 10 module package boundaries. |
| **Phase 2** | **Identity and Security** | **COMPLETED** | User/Role/RefreshToken entities (`V2__identity_schema.sql`), BCrypt password hashing, JWT access + rotating refresh tokens, RBAC (`PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`), object-level auth, admin role/status management, and audit logging. |
| **Phase 3** | **Provider and Facility Directory** | **COMPLETED** | Specialty catalog (`specialties`), facility registry (`facilities`), doctor profiles (`provider_profiles`, `qualifications`, `registrations`), affiliations (`provider_facilities`), administrative verification workflow, and non-sponsored discovery search (`/api/v1/discovery/providers`). |
| **Phase 4** | **Appointment Management** | **COMPLETED** | Schedules (`provider_schedules`, `provider_date_availabilities`), blocked dates, dynamic slot materialization (`appointment_slots`), pessimistic locking (`PESSIMISTIC_WRITE`), double-booking prevention, concurrency control, lifecycle booking/cancel/reschedule, and audit tracking. |
| **Phase 5** | **Patient Interface** | **COMPLETED** | Responsive React 19 + TypeScript patient web app: landing page, auth (`/login`, `/register`), specialty directory, neutral provider search, provider/facility profiles, live slot availability & booking, appointment history & cancellation, dashboard, and account settings. |
| **Phase 6** | **Provider and Facility Dashboards** | **COMPLETED** | Role-protected Provider Portal (`/provider/dashboard`) and Facility Administration Portal (`/facility/dashboard`), facility-scoped backend authorization (`/facilities/me`, provider associations, facility schedules, facility appointments), and cross-facility access control tests. |
| **Phase 7** | **Documents and Notifications** | **COMPLETED** | Supporting modules (`V5__supporting_modules_schema.sql`): owner-restricted `patient_documents` with `DocumentStorageAdapter`, `notifications` with `RECORDED` status & no-op Email/SMS interfaces, and `journey` facility/appointment navigation endpoints. |
| **Phase 8** | **Journey Planning & AI Assistance** | **COMPLETED** | Facility travel/navigation endpoints (`journey`), decoupled Python FastAPI AI service (`ai-service/`), Spring Boot `com.swasthyapath.ai` safety/fallback integration, and React Search Assistant (`/assistant`). |
| **Phase 9** | **Testing and Technical Review** | **COMPLETED** | Full clean backend build & test (`mvn clean test`: 28/28 passing), frontend production build & lint (`tsc -b && vite build`, `oxlint`: 0 errors), security/architecture review, and updated architecture/database/API/security docs. |
| **Phase 10** | **Controlled Evaluation & Pilot Prep** | **COMPLETED (Prototype Handover)** | Final prototype review (`10_FINAL_PROTOTYPE_REVIEW.md`) with honest feature classifications, known limitations, security gaps, and developer handover instructions. Not production-ready. |
| **Phase 11** | **Setup & Launch Documentation (MD & PDF)** | **COMPLETED** | Developer onboarding guide (`docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.md` and `.pdf`) verified against actual repo configuration, ports, env vars, and commands. |

---

## Current Architecture
- **Paradigm:** Modular Monolith
- **Core Backend:** Single deployable Spring Boot application with strictly defined internal business module boundaries (`identity`, `patient`, `provider`, `clinic`, `discovery`, `appointment`, `document`, `notification`, `journey`, `ai`).
- **Data Tier:** Centralized PostgreSQL relational database managed with Flyway migrations.
- **Frontend Tier:** Responsive Single Page Application (SPA) built with React and TypeScript, structured by role/feature.
- **AI Subsystem:** Decoupled external Python service accessed solely through validated backend REST interfaces. Spring Boot backend remains the sole source of truth; AI outputs are treated as untrusted input.

---

## Pinned Technology Stack

| Component | Pinned Technology | Version | Role / Details |
|---|---|---|---|
| **Primary Backend Language** | Java (OpenJDK Temurin) | 21.0.6 LTS | Application programming language |
| **Backend Framework** | Spring Boot | 3.4.3 | Modular monolithic web service |
| **Build System** | Apache Maven | 3.9.9 | Dependency management and build automation |
| **Database** | PostgreSQL | 18.x / 16.x | Relational data persistence |
| **ORM / Data Access** | Spring Data JPA / Hibernate | 3.4.3 / 6.6.8 | Object-relational mapping |
| **Database Migrations** | Flyway | 10.20.1 | Versioned database schema migrations |
| **Security & Auth** | Spring Security + JJWT | 6.4.3 / 0.12.6 | Stateless JWT access tokens, DB-hashed rotating refresh tokens, BCrypt, RBAC |
| **API Contract / Docs** | SpringDoc OpenAPI | 2.8.5 | REST API documentation (`/api/v1`, `/swagger-ui.html`) |
| **Backend Testing** | JUnit 5, Mockito, H2 | 5.11.4 / 2.3.232 | Unit and isolated integration test suites |
| **Frontend Framework** | React | 19.3.1 | Component-driven user interface |
| **Frontend Language** | TypeScript | 7.0.2 | Type safety for client application |
| **Frontend Bundler** | Vite | 8.4.0 | Development server and production bundler |
| **Routing** | React Router DOM | 7.2.0 | Declarative client routing |
| **Version Control** | Git | 2.54.0 | Distributed source control |

---

## Known Limitations & Constraints
1. **Database Authentication Configuration:** PostgreSQL 18 service is running locally on port 5432, but developer credentials must be set in `.env` before live database synchronization can occur. In-memory H2 configuration is isolated for offline unit tests.
2. **Clinical Boundaries:** Platform is strictly for healthcare navigation and logistical coordination. Autonomous diagnosis, prescription generation, clinical monitoring, triage, and automated medical advice are strictly excluded.
3. **Excluded Capabilities (V1 Prototype):** Telemedicine/teleconsultation, insurance claims processing, payment processing/gateway reconciliation, and full Electronic Health Record (EHR) interoperability are out of scope for the initial prototype.
4. **Data Isolation & Synthetic Data:** The initial prototype must only run with synthetic patient data and clearly labeled sample provider/facility data. No real patient data or unverified hospital claims may be used.
5. **Security Pre-requisites:** Prototype is not production-ready until complete third-party security, legal (DPDP Act), and clinical compliance reviews are executed.

---

## Important Development Decisions
- **Decision 01 (Architecture):** Maintain a Modular Monolith rather than distributed microservices to minimize operational complexity, ensure transactional integrity for appointment bookings, and simplify local testing.
- **Decision 02 (Booking Concurrency):** Enforce slot exclusivity at the database and backend transaction level rather than relying on frontend checks.
- **Decision 03 (AI Safety Isolation):** AI assistance is isolated behind the Spring Boot backend. The AI service will never possess direct database access, cannot confirm appointments, and cannot alter provider credentials.
- **Decision 04 (Documentation-Driven Tracking):** All development phases must be preceded and followed by architectural and build reporting within the `docs/` tree to maintain full auditability and maintainer transparency.
- **Decision 05 (Non-Blocking Dev Startup):** HikariCP `initialization-fail-timeout: -1` and explicit `PostgreSQLDialect` configuration are set in `application-dev.yml` to permit backend web and health endpoints to boot cleanly while database credentials are being provisioned.
- **Decision 06 (Unified API & Security Contracts):** All REST errors (including 401/403 from Spring Security and validation errors) emit standardized `ApiErrorResponse` JSON envelopes with `X-Correlation-Id` tracing and no stack-trace exposure.
- **Decision 07 (JWT + Rotating Refresh Tokens):** Identity uses short-lived HS256 JWT access tokens paired with SHA-256-hashed opaque refresh tokens stored in PostgreSQL, enabling token rotation, server-side logout, and instant revocation on account suspension.
