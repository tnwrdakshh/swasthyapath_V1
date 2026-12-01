# Build Report 02: Spring Boot Backend Architecture

- **Document:** `02_BACKEND_ARCHITECTURE.md`
- **Project:** SwasthyaPath_V1
- **Specification Reference:** `docs/SwasthyaPath_Project_Specification_V1.md` (Version 1.0)
- **Phase:** Phase 1 — Backend Foundation
- **Date:** 2026-11-30
- **Status:** Complete / Verified

---

## 1. Package Structure and Architecture

The backend follows a **Modular Monolith** architecture. Clear domain boundaries are established in the Java package structure under `com.swasthyapath`:

```text
com.swasthyapath
├── SwasthyaPathApplication.java     # Application entry point
├── config/                          # Cross-cutting web & OpenAPI configurations
│   ├── OpenApiConfig.java           # OpenAPI 3.1 specification & security schemes
│   └── WebConfig.java               # CORS & Web MVC settings
├── common/                          # Reusable cross-cutting infrastructure
│   ├── api/                         # Common API envelopes
│   │   ├── ApiResponse.java         # Unified success envelope
│   │   ├── ApiErrorResponse.java    # Standard error envelope
│   │   └── ValidationErrorDetail.java
│   ├── exception/                   # Global exception handling
│   │   ├── BaseApiException.java    # Abstract status-aware domain exception
│   │   ├── ResourceNotFoundException.java (404)
│   │   ├── BadRequestException.java (400)
│   │   ├── UnauthorizedException.java (401)
│   │   ├── ForbiddenException.java (403)
│   │   ├── ConflictException.java (409)
│   │   └── GlobalExceptionHandler.java (@RestControllerAdvice)
│   └── filter/                      # HTTP request filters
│       └── CorrelationIdFilter.java # X-Correlation-Id tracing & request logger
├── security/                        # Security foundation
│   ├── SecurityConfig.java          # Security filter chain, stateless session, RBAC base
│   ├── RestAuthenticationEntryPoint.java # JSON 401 response handler
│   └── RestAccessDeniedHandler.java      # JSON 403 response handler
├── health/                          # Health & operational verification
│   ├── HealthController.java        # /api/v1/health REST controller
│   └── HealthResponse.java          # Health payload DTO
├── identity/                        # Module 1: Accounts, auth, RBAC
│   └── package-info.java
├── patient/                         # Module 2: Patient profiles & demographics
│   └── package-info.java
├── provider/                        # Module 3: Doctor profiles, credentials, verification
│   └── package-info.java
├── clinic/                          # Module 4: Healthcare facilities & affiliations
│   └── package-info.java
├── discovery/                       # Module 5: Search & filtering (read-only)
│   └── package-info.java
├── appointment/                     # Module 6: Schedules, slots, transactional booking
│   └── package-info.java
├── document/                        # Module 7: Medical document metadata & secure refs
│   └── package-info.java
├── notification/                    # Module 8: Multi-channel notifications
│   └── package-info.java
├── journey/                         # Module 9: Travel guidance & logistics
│   └── package-info.java
└── ai/                              # Module 10: External AI assistance adapter
    └── package-info.java
```

---

## 2. Module Responsibilities and Boundaries

| Module | Core Responsibility | Dependency Direction |
|---|---|---|
| **Identity** | User credentials, password hashing (BCrypt), RBAC assignments, token lifecycle. | Independent foundational module. |
| **Patient** | Patient profiles, demographic records, language preferences. | Depends on Identity (user mapping). |
| **Provider** | Doctor profiles, qualifications, medical council registration, verification lifecycle. | Depends on Identity, Clinic (affiliations). |
| **Clinic** | Healthcare facilities (hospitals/clinics), locations, operating hours. | Independent or associated with Provider. |
| **Discovery** | Filtered search engine across specialties, locations, fees. Strictly read-only. | Reads Provider, Clinic, Specialty data. |
| **Appointment** | Provider availability schedules, slot calculation, transactional booking concurrency. | Depends on Provider, Clinic, Patient. |
| **Document** | Patient medical document metadata, access-controlled document references. | Depends on Patient. |
| **Notification** | Asynchronous alerts (in-app, email, SMS) with strict preview privacy masking. | Triggered by Appointment, Identity events. |
| **Journey** | Logistical navigation, transit directions, external navigation links. | Reads Clinic location data. |
| **AI Integration** | Adapter client for external Python AI service, prompt safety checks, response validation. | Interacts via REST; no direct DB write access. |

---

## 3. Dependency Decisions

The following dependencies were integrated and pinned in `backend/pom.xml`:

- **Spring Boot Starter Security:** Foundation for authentication, method-level authorization (`@EnableMethodSecurity`), and BCrypt password hashing.
- **Spring Security Test:** Included in test scope for security slice testing.
- **SpringDoc OpenAPI (`springdoc-openapi-starter-webmvc-ui:2.8.5`):** Pinned for OpenAPI 3.1 contract generation and interactive Swagger UI.
- **Flyway Core & Flyway Database PostgreSQL (`10.20.1`):** Version-controlled database schema migrations.
- **Spring Data JPA & Hibernate (`6.6.8.Final`):** Persistence abstraction with explicit `PostgreSQLDialect`.
- **HikariCP:** Connection pooling with `initialization-fail-timeout: -1` in dev profile to support non-blocking boot during early setup.

---

## 4. Configuration and Environment Management

- **Logging (`application.yml`):**
  Structured console logging format incorporating the MDC correlation ID:
  ```text
  %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId:-SYSTEM}] %-5level %logger{36} - %msg%n
  ```
- **Correlation ID Filter (`CorrelationIdFilter`):**
  Intercepts every incoming request, captures `X-Correlation-Id` or `X-Request-Id` (or generates a random UUID), sets it in SLF4J MDC, writes `X-Correlation-Id` to response headers, and logs duration.
- **Profiles:**
  - `dev`: Standard development profile with PostgreSQL configuration and non-blocking datasource startup.
  - `test`: Offline test profile using in-memory H2 with PostgreSQL compatibility mode, automated Flyway migration execution, and schema validation.

---

## 5. Database Migration Setup

- **Migration Directory:** `src/main/resources/db/migration/`
- **Baseline Migration:** `V1__initial_infrastructure.sql`
  - Defines the foundational `audit_logs` table for recording security, verification, and administrative lifecycle events.
  - Creates indexes on `actor_id`, `created_at`, and `(resource_type, resource_id)`.
  - Avoids speculative table creation; business entities will be migrated incrementally in their respective phases.
- **Verification:** Verified during `mvn test` that Flyway automatically creates `flyway_schema_history`, executes `V1__initial_infrastructure.sql`, and verifies table existence in the catalog.

---

## 6. Security Foundation

- **Stateless Configuration:** Session creation policy is set to `STATELESS`.
- **CSRF:** Disabled for stateless REST APIs.
- **Public Endpoints:**
  - `/api/v1/health/**`
  - `/actuator/**`
  - `/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`
  - `/api/v1/auth/**` (reserved for authentication endpoints)
- **Protected Endpoints:** All other endpoints require authentication (`anyRequest().authenticated()`).
- **Standardized Security Errors:**
  - `RestAuthenticationEntryPoint`: Emits HTTP 401 with `ApiErrorResponse` JSON when unauthenticated.
  - `RestAccessDeniedHandler`: Emits HTTP 403 with `ApiErrorResponse` JSON when unauthorized.
- **Password Encoder:** `BCryptPasswordEncoder` bean registered in the application context.

---

## 7. Common API Conventions & Error Handling

- **Success Envelope (`ApiResponse<T>`):**
  ```json
  {
    "success": true,
    "message": "Operation successful",
    "data": { ... },
    "timestamp": "2026-11-30T04:17:35.216552400Z"
  }
  ```
- **Error Envelope (`ApiErrorResponse`):**
  ```json
  {
    "status": 401,
    "error": "UNAUTHORIZED",
    "message": "Authentication is required to access this resource.",
    "path": "/api/v1/patients/me",
    "timestamp": "2026-11-30T04:17:44.117931300Z"
  }
  ```
- **Global Exception Handler (`GlobalExceptionHandler`):**
  Translates `BaseApiException`, `MethodArgumentNotValidException`, `ConstraintViolationException`, `AuthenticationException`, `AccessDeniedException`, and uncaught `Exception` into consistent `ApiErrorResponse` payloads without exposing internal stack traces.

---

## 8. Build and Test Results

- **Maven Test Execution:**
  - Command: `mvn clean test`
  - Status: `[INFO] BUILD SUCCESS` (Total time: 30.003s)
  - Results: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`
  - Test Cases:
    1. `contextLoads`: Spring context initializes with all modules and security beans.
    2. `healthEndpointReturnsUp`: `/api/v1/health` returns status `UP`.
    3. `healthEndpointIsPubliclyAccessibleAndReturnsStructuredJson`: HTTP 200, correlation ID header verified.
    4. `securedEndpointWithoutAuthenticationReturnsStandard401ErrorResponse`: HTTP 401 with standard error JSON.
    5. `openApiDocumentationEndpointsArePubliclyAccessible`: OpenAPI 3.1.0 contract served at `/api-docs`.
    6. `flywayMigrationExecutedAndCreatedAuditTable`: Flyway executed `V1__initial_infrastructure.sql`.
- **Live Server Verification:**
  - Executable JAR launched on port `8080`.
  - `/api/v1/health` returned HTTP 200 with active profile and `X-Correlation-Id`.
  - `/api/v1/patients/me` rejected unauthenticated request with HTTP 401 and `ApiErrorResponse`.
  - `/api-docs` served 11 tagged domains matching modular architecture.

---

## 9. Known Limitations

- **Database Credentials:** Local PostgreSQL 18 instance on port 5432 requires password credentials configured in `.env` before live dev schema migrations run against it.
- **Business Modules:** Module boundaries and package structures are established; business logic, entities, and services are deferred to subsequent designated phases (Phase 2 for Identity, Phase 3 for Provider/Clinic, Phase 4 for Appointments).
