# Build Report 10: Final System Integration and Prototype Review

> **Prototype Disclaimer:** SwasthyaPath_V1 is an early-stage technical prototype. It has **not** undergone a formal third-party security audit, clinical validation, or regulatory approval (including India's Digital Personal Data Protection Act). It must only be operated with synthetic data.

---

## 1. Project Summary
**SwasthyaPath_V1** is a healthcare navigation and patient coordination platform built for India-focused patient discovery, provider/facility credential transparency, and double-booking-safe appointment coordination.

---

## 2. Implemented Modules
- **`identity`**: User registration, login, BCrypt hashing, JWT access + DB-hashed rotating refresh tokens, RBAC (`PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`), admin user status/role management, audit logging.
- **`provider` & `clinic`**: Provider profiles, qualifications, medical council registrations, specialty catalog (12 seeded specialties), healthcare facilities, facility-provider associations, and `PLATFORM_ADMIN`-only verification workflows.
- **`discovery`**: Neutral, non-sponsored JPA Specification search across providers and facilities.
- **`appointment`**: Weekly schedules, date-specific overrides, blocked dates, discrete slot materialization, pessimistic write locking (`PESSIMISTIC_WRITE`), double-booking prevention, rescheduling, cancellation, and status history.
- **`document`**: Categorized patient document metadata, pluggable `DocumentStorageAdapter` (`LocalDocumentStorageAdapter`), owner-restricted authenticated download, and retention deletion.
- **`notification`**: In-application notification persistence (`DeliveryStatus.RECORDED`), read/unread state, appointment lifecycle hooks, and no-op Email/SMS interfaces (`EXTERNAL_DISPATCH_SKIPPED`).
- **`journey`**: Facility location, accessibility info, and deterministic Google Maps / OpenStreetMap navigation links with logistical disclaimers.
- **`ai` & `ai-service/`**: Stateless Python FastAPI service + Spring Boot `AiSafetyValidator` (PII redaction, emergency guidance, disallowed clinical claim filtering) and graceful backend fallback.

---

## 3. Implemented User Workflows & Feature Classification

| Feature / Workflow | Classification | Verification Evidence / Notes |
|---|---|---|
| **Patient Registration & Login** | `COMPLETE` | Verified via `IdentitySecurityIntegrationTests` + React `RegisterPage`/`LoginPage`. |
| **Provider & Facility Discovery** | `COMPLETE` | Verified via `ProviderFacilityIntegrationTests` + `SpecialtyDirectoryPage`, `ProviderSearchPage`, `ProviderProfilePage`, `FacilityInformationPage`. |
| **Appointment Availability, Booking & Cancellation** | `COMPLETE` | Verified via `AppointmentIntegrationTests` (including multi-threaded concurrency test) + `AppointmentBookingPage`, `MyAppointmentsPage`. |
| **Appointment Rescheduling** | `PARTIALLY_COMPLETE` | Backend endpoint (`POST /api/v1/appointments/{id}/reschedule`) is implemented and tested; frontend rescheduling modal is not yet built. |
| **Provider Profile, Availability & Appointment Dashboard** | `COMPLETE` | Verified via `ProviderFacilityIntegrationTests`, `AppointmentIntegrationTests`, and `ProviderDashboardPage`. |
| **Facility Administration Dashboard** | `COMPLETE` | Verified via `FacilityAdminAuthorizationIntegrationTests` (cross-facility `403 Forbidden`) and `FacilityDashboardPage`. |
| **Platform Admin Verification & User Admin** | `PARTIALLY_COMPLETE` | Backend endpoints (`PATCH /providers/{id}/verification`, `PATCH /facilities/{id}/verification`, `/api/v1/admin/users/**`) are implemented and tested; dedicated React Admin UI is not yet built. |
| **Patient Documents** | `PARTIALLY_COMPLETE` | Backend upload/list/download/delete with owner-only access is implemented and tested (`SupportingFeaturesIntegrationTests`); frontend UI tab is not yet built. |
| **In-App Notifications** | `PARTIALLY_COMPLETE` | Backend persistence, appointment hooks, unread count, and mark-read are implemented and tested; frontend notification bell/drawer is not yet built. |
| **External Email / SMS Delivery** | `NOT_IMPLEMENTED` | Abstracted behind `ExternalNotificationChannel` (`NoOpEmailNotificationChannel`, `NoOpSmsNotificationChannel` returning `EXTERNAL_DISPATCH_SKIPPED`). |
| **Journey Planning** | `PARTIALLY_COMPLETE` | Backend `/api/v1/journey/**` endpoints are implemented and tested; dedicated frontend map-link widget on `MyAppointmentsPage` is not yet wired. |
| **Separate AI Navigation Service** | `PARTIALLY_COMPLETE` | Spring Boot `com.swasthyapath.ai`, safety validator, fallback paths, and React `/assistant` page are complete and tested; `ai-service/app/main.py` could not be executed live because Python is not installed on the host. |

---

## 4. Technology Versions
- **Java**: 21.0.6 LTS (Eclipse Adoptium Temurin)
- **Spring Boot**: 3.4.3 (`Spring Data JPA`, `Spring Security`, `Hibernate 6.6.8`, `Validation`)
- **Apache Maven**: 3.9.9
- **Database / Migrations**: PostgreSQL 18.x / 16.x (tested offline with H2 2.3.232 in `MODE=PostgreSQL`), Flyway 10.20.1
- **Security / Docs**: JJWT 0.12.6, SpringDoc OpenAPI 2.8.5
- **Frontend**: React 19.3.1, TypeScript 7.0.2, Vite 8.4.0, React Router DOM 7.18.7, Oxlint 1.94.0
- **AI Microservice**: Python FastAPI 0.115.6 / Uvicorn 0.34.0 (code authored; runtime not executed on host)

---

## 5. Architecture Summary
- **Modular Monolith** (`com.swasthyapath.*`) with strict package boundaries, DTO-only controller contracts, `@Transactional` service boundaries, unified `ApiResponse<T>` / `ApiErrorResponse`, and `CorrelationIdFilter`.
- **Documentation**: [docs/architecture/README.md](file:///d:/SwasthyaPath_V1/docs/architecture/README.md)

---

## 6. Database Overview
- 5 Flyway migrations (`V1` through `V5`) defining 18 tables across identity, provider/facility catalog, scheduling/appointments, audit logs, documents, and notifications.
- Enforces `appointments.slot_id UNIQUE` and `uq_slot_interval` to prevent double booking at the database level.
- **Documentation**: [docs/database/README.md](file:///d:/SwasthyaPath_V1/docs/database/README.md)

---

## 7. API Documentation Location
- **Runtime Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Runtime OpenAPI JSON**: `http://localhost:8080/api-docs`
- **Static Summary**: [docs/api/README.md](file:///d:/SwasthyaPath_V1/docs/api/README.md)

---

## 8. Build Results
1. **Backend Clean Build & Test**:
   - Command: `mvn -f backend/pom.xml clean test`
   - Result: **BUILD SUCCESS** (157 main Java files compiled, 8 test classes compiled, Flyway V1–V5 migrations validated and applied cleanly).
2. **Frontend Production Build & Lint**:
   - Command: `npm --prefix frontend run build` (`tsc -b && vite build`) -> **Passed** (52 modules transformed, 0 errors).
   - Command: `npm --prefix frontend run lint` (`oxlint`) -> **Passed with 0 errors** (9 non-blocking warnings across 33 files).

---

## 9. Test Results
- **Backend Automated Suite** (`mvn -f backend/pom.xml clean test`):
  - **28 tests run, 0 failures, 0 errors, 0 skipped**:
    - `SwasthyaPathApplicationTests` (2 tests): Context & health endpoint.
    - `SwasthyaPathArchitectureTests` (4 tests): 401/403 JSON responses, OpenAPI availability, Flyway `audit_logs`.
    - `IdentitySecurityIntegrationTests` (6 tests): Registration, BCrypt hashing, privilege escalation block, login/refresh/logout, RBAC, object-level auth.
    - `ProviderFacilityIntegrationTests` (3 tests): Specialties, facility verification permissions, provider lifecycle, non-sponsored search, validation.
    - `FacilityAdminAuthorizationIntegrationTests` (1 test): Facility-scoped admin isolation & cross-facility `403 Forbidden`.
    - `AppointmentIntegrationTests` (3 tests): Full booking/reschedule/cancel lifecycle, multi-threaded concurrent booking (`1` success / `1` conflict), blocked dates.
    - `SupportingFeaturesIntegrationTests` (2 tests): Document ownership/access/deletion, booking notifications & read state, journey URLs.
    - `AiIntegrationTests` (7 tests, `@MockitoBean` for `AiServiceClient`): Missing credentials fallback, emergency guidance, grounded search, invalid AI rejection, service failure fallback, PII redaction, specialty explain & platform help.
- **Frontend Automated Tests**: No unit/E2E test runner (Vitest/Playwright) is configured; verified via TypeScript strict compilation and `oxlint`.

---

## 10. Known Bugs
- No open test failures or compilation errors observed in the current build.
- **Minor UI/Lint Warnings**: 9 `oxlint` React Compiler / hooks warnings (`set-state-in-effect` and `exhaustive-deps` in `HealthStatusPage`, `MyAppointmentsPage`, `AuthContext`, `ProviderDashboardPage`, `FacilityDashboardPage`).

---

## 11. Known Security Limitations
*(A formal security audit has NOT been completed.)*
1. Frontend stores JWT access token in `localStorage` (`sp_access_token`) rather than `HttpOnly` cookies.
2. Fallback development `JWT_SECRET` in `application.yml` must be overridden via environment variables in any non-local deployment.
3. No API rate limiting on `/api/v1/auth/**` or `/api/v1/ai/**`.
4. `LocalDocumentStorageAdapter` stores unencrypted binaries on local disk.
5. `ProviderController.getMyProfile` / `FacilityController.updateFacility` rely on `createdByUserId` for single-owner facility administration; multi-admin delegation per facility is not yet modeled.

---

## 12. Incomplete Features
- Frontend UI for **Platform Admin** verification & user management.
- Frontend UI for **Patient Documents**, **Notifications Bell**, **Appointment Rescheduling**, and **Journey Map Links**.
- Live Python runtime execution of `ai-service/` (blocked on Python availability in current Windows environment) and LLM provider integration.
- Automated frontend E2E / component test suite (Vitest / Playwright).

---

## 13. External Integrations Not Configured
- **PostgreSQL Live Credentials**: Local PostgreSQL 18 service on port 5432 requires developer credentials in `.env` (offline tests use H2 `MODE=PostgreSQL`).
- **Email & SMS Gateways**: `NoOpEmailNotificationChannel` and `NoOpSmsNotificationChannel` only.
- **Cloud Object Storage**: S3/GCS adapter not yet implemented behind `DocumentStorageAdapter`.
- **LLM API Credentials**: `AI_SERVICE_ENABLED=false` by default.

---

## 14. Production-Readiness Gaps
- Third-party penetration testing and OWASP security review.
- Legal and DPDP Act (India) compliance review before processing real patient data.
- Production PostgreSQL backup/HA, encrypted object storage, rate limiting, and `HttpOnly` cookie session hardening.
- Clinical review of emergency escalation wording and specialty descriptions.

---

## 15. Recommended Next Development Steps
1. Configure local `.env` PostgreSQL credentials and run `mvn spring-boot:run` + `npm run dev` together for live browser walkthroughs.
2. Install Python 3.11+ and run `ai-service` locally (`uvicorn app.main:app --port 8090`) with `AI_SERVICE_ENABLED=true`.
3. Add frontend UI views for Platform Admin verification, Patient Documents, Notifications, Rescheduling, and Journey links.
4. Add Playwright E2E tests and Vitest component tests in `frontend/`.
5. Replace `localStorage` JWT handling with `HttpOnly` cookies and implement encrypted object storage before any pilot deployment.
