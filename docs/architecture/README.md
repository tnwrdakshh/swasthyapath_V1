# SwasthyaPath_V1 Architecture Overview

## 1. Architectural Style: Modular Monolith
SwasthyaPath_V1 is implemented as a **Modular Monolith** in Java 21 + Spring Boot 3.4.3, paired with a React 19 + TypeScript SPA and an isolated Python FastAPI AI navigation service (`ai-service/`).

```text
React 19 + TypeScript SPA (frontend/)
   -> Spring Boot 3.4.3 Modular Monolith (backend/) [Source of Truth]
      ├── PostgreSQL (Flyway V1–V5 migrations)
      ├── LocalDocumentStorageAdapter (abstracted via DocumentStorageAdapter)
      └── Optional HTTP -> Python FastAPI AI Service (ai-service/) [Stateless, No DB]
```

## 2. Backend Module Boundaries (`com.swasthyapath`)
- **`identity`**: User registration, login, BCrypt password hashing, JWT access + rotating DB-hashed refresh tokens, RBAC (`PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`), admin user management.
- **`patient`**: Reserved package boundary for patient-specific extensions (core patient user & appointment flows currently operate via `identity`, `appointment`, `document`, `notification`).
- **`provider`**: Doctor profiles, academic qualifications, medical council registrations, clinical specialty catalog (`specialties`), and `PLATFORM_ADMIN`-only verification workflow.
- **`clinic`**: Healthcare facilities (`facilities` / `healthcare_facilities`), facility-admin ownership scoping, and facility-provider associations.
- **`discovery`**: Non-sponsored, neutral JPA Specification search and filtering across providers and facilities.
- **`appointment`**: Weekly schedules, date-specific overrides, blocked dates, discrete slot materialization (`appointment_slots`), pessimistic write locking (`PESSIMISTIC_WRITE`), double-booking prevention, rescheduling, cancellation, and append-only `appointment_status_history`.
- **`document`**: Categorized patient document metadata, `DocumentStorageAdapter` abstraction, authenticated owner-restricted binary download, and retention deletion.
- **`notification`**: In-application notification persistence (`DeliveryStatus.RECORDED`), read/unread state, appointment lifecycle hooks, and no-op external Email/SMS channel interfaces (`EXTERNAL_DISPATCH_SKIPPED`).
- **`journey`**: Facility location, address, accessibility info, and deterministic external map links (Google Maps & OpenStreetMap) with logistical disclaimers.
- **`ai`**: `AiServiceClient` HTTP adapter, `AiSafetyValidator` (PII redaction, emergency guidance, disallowed clinical claim filtering), and `AiNavigationService` grounded in `DiscoveryService` and `SpecialtyRepository`.
- **`common` & `security`**: Unified `ApiResponse`/`ApiErrorResponse`, `GlobalExceptionHandler`, `CorrelationIdFilter`, `AuditService`, `SecurityConfig`, `JwtAuthenticationFilter`.

## 3. Dependency Rules
- Controllers delegate strictly to Services and return DTOs (`ApiResponse<T>` / `ApiErrorResponse`).
- Entities are never exposed directly in REST responses.
- AI outputs are treated as untrusted external data and validated before use.
