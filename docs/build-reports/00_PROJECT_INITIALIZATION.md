# Build Report 00: Project Initialization and Specification Review

- **Document:** `00_PROJECT_INITIALIZATION.md`
- **Project:** SwasthyaPath_V1
- **Specification Reference:** `docs/SwasthyaPath_Project_Specification_V1.md` (Version 1.0)
- **Date:** 2026-11-30
- **Status:** Complete / Approved for Next Phase

---

## 1. Files Inspected

During this initialization phase, the following workspace files and environment components were inspected:

1. **`SwasthyaPath_Project_Specification_V1.md`** (located at workspace root, 68,551 bytes, 2,371 lines):
   - Fully read and analyzed across all 29 sections.
   - Replicated to `docs/SwasthyaPath_Project_Specification_V1.md` in accordance with the project documentation architecture.
2. **Workspace Directory Structure (`D:\SwasthyaPath_V1`)**:
   - Initial state: Contained solely the root specification markdown file.
   - Documentation directories created under `docs/`:
     - `docs/architecture/`
     - `docs/database/`
     - `docs/api/`
     - `docs/security/`
     - `docs/research/`
     - `docs/build-reports/`
3. **Host Runtime Environment**:
   - Node.js & npm: Node.js runtime and npm (v11.19.0) available.
   - Git: Git version 2.54.0.windows.1 detected.
   - Java / Maven: `java` and `mvn` executables were not found in the active environment `PATH`.
   - PostgreSQL: `psql` command-line utility was not found in the active environment `PATH`.

---

## 2. Specification Summary & Requirements

SwasthyaPath is a **healthcare navigation and patient coordination platform** engineered to solve critical accessibility and information barriers in India's healthcare landscape (specifically mitigating unnecessary travel, unverified provider credentials, and outdated appointment availability).

### Primary Principles & Boundaries
- **Core Mission:** Improve access to healthcare services; it is **not** an engine to automate medicine.
- **Strict Clinical Boundaries (Out of Scope for V1 Prototype):**
  - No autonomous disease diagnosis.
  - No AI-generated prescriptions or treatment advice.
  - No clinical monitoring or triage automation.
  - No direct integration with medical devices or clinical hardware.
  - No full EHR replacement, live telemedicine, or insurance claim/payment settlement in this phase.
- **Prototype Objective:** Establish a robust, testable, and demonstrable modular monolith with verified provider workflows, transactional booking concurrency, and responsive role-based dashboards.

### User Roles Supported
1. `PATIENT`: Discover verified providers/facilities, review consultation fees, book/cancel appointments, store medical documents, receive notifications.
2. `DOCTOR`: Manage professional profile, submit qualifications for verification, manage availability schedules, review appointment requests.
3. `CLINIC_ADMIN` / `HOSPITAL_ADMIN`: Manage facility metadata, associate providers, configure capacity, view appointments.
4. `PLATFORM_ADMIN`: Verify provider and facility credentials, audit sensitive actions, manage user permissions and reference data.

---

## 3. Proposed Development Phases

The project roadmap follows an incremental, phased progression (Phases 0 through 10):

- **Phase 0 — Project Foundation:** Establish multi-tier workspace (`backend/`, `frontend/`, `ai-service/`, `docs/`, `scripts/`), Maven configuration, Spring Boot setup, React+TypeScript+Vite scaffolding, PostgreSQL configuration, environment definitions, and CI/build scripts.
- **Phase 1 — Backend Foundation:** Core configuration, Flyway migration setup, global exception/error handling, standardized API response envelopes, validation layers, OpenAPI 3.0 documentation.
- **Phase 2 — Identity and Security:** User accounts, credentials, RBAC enforcement (`PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`), Spring Security integration, token/session management.
- **Phase 3 — Provider and Facility Directory:** Data modeling for specialties, providers, facilities, qualifications, verification status workflows, and discovery/filter search endpoints.
- **Phase 4 — Appointment Management:** Availability modeling, scheduling rules, slot management, transactional booking engine, concurrency safeguards against double-booking, status transition tracking.
- **Phase 5 — Patient Interface:** Responsive React UI for discovery, facility exploration, doctor profiles, booking flows, and personal appointment history.
- **Phase 6 — Provider and Facility Dashboards:** Provider dashboard (schedules, appointment rosters) and facility administration dashboard (capacity, doctor associations).
- **Phase 7 — Documents and Notifications:** Document metadata management, secure file upload references, multi-channel notification engine (in-app, email, SMS).
- **Phase 8 — Journey Planning & AI Assistance:** Facility navigation links, journey guidance, isolated Python AI auxiliary service for natural-language query assistance and specialty explanations (with rigid safety guardrails).
- **Phase 9 — Testing and Technical Review:** Comprehensive test execution (JUnit 5, Mockito, Vitest, React Testing Library, concurrency simulations, security boundary validation).
- **Phase 10 — Controlled Evaluation & Pilot Readiness:** Prototype demonstration, user workflow review, pilot readiness assessment for a single cooperating healthcare facility in India.

---

## 4. Initial System Architecture

```text
               +-------------------------------------------+
               |     Frontend Application (React + TS)     |
               |  (Patient UI, Doctor, Clinic, Admin)      |
               +-------------------------------------------+
                                     |
                                REST API (/api/v1)
                                     v
+-------------------------------------------------------------------------+
|                  JAVA + SPRING BOOT MODULAR MONOLITH                    |
|                                                                         |
|  [Identity]   [Patient]    [Provider]    [Clinic]    [Discovery]        |
|  [Appointment] [Document]  [Notification] [Journey]  [AI Integration]   |
+-------------------------------------------------------------------------+
       |                                             |
  Spring Data JPA                                REST (Internal)
       v                                             v
+-------------------+                      +-----------------------+
|    PostgreSQL     |                      | External AI Service   |
| (Flyway Managed)  |                      | (Python / Decoupled)  |
+-------------------+                      +-----------------------+
```

### Architectural Decisions
1. **Modular Monolith:** Single deployment unit for the backend core, avoiding microservice operational overhead while enforcing clear intra-process package boundaries.
2. **Decoupled AI Engine:** The AI capability is physically separated as an auxiliary Python REST service. The Spring Boot backend acts as a strict gateway: validating requests, sanitizing user data, validating AI output, and grounding search results in factual PostgreSQL database records.
3. **Source of Truth:** Spring Boot backend and PostgreSQL database enforce all business logic, booking exclusivity, and authorization. The frontend is treated as an untrusted client.

---

## 5. Main Module Responsibilities

| Module | Core Responsibility |
|---|---|
| **Identity** | User credentials, password hashing, JWT/session management, RBAC assignment, account lifecycle. |
| **Patient** | Patient profiles, demographic data, communication preferences, patient-owned data boundaries. |
| **Provider** | Doctor profiles, qualifications, medical council registration details, verification workflow states (`PENDING`, `VERIFIED`, etc.), facility affiliations. |
| **Clinic** | Healthcare facilities (hospitals/clinics), operating hours, location details, facility-provider association mappings. |
| **Discovery** | Filtered search engine across specialties, locations, languages, and fees. Strictly presents factual, non-sponsored results. |
| **Appointment** | Provider availability schedules, slot calculation/reservation, transactional booking with pessimistic/optimistic locking, status transitions (`PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `NO_SHOW`). |
| **Document** | Patient medical document metadata, access-controlled document references, secure storage abstractions. |
| **Notification** | Event-driven notifications (in-app alerts, email/SMS triggers) with strict privacy masking in previews. |
| **Journey** | Logistical directions, travel planning assistance, links to mapping services. |
| **AI Integration** | Client adapter for external Python AI service, prompt safety boundary checks, response parsing, and fallback handling. |

---

## 6. Identified Dependencies

### 6.1 Tooling & Platform Runtime
- **Java Development Kit (JDK 17 or 21 LTS):** Required for Spring Boot compilation and execution. *(Needs PATH configuration in Phase 0)*
- **Apache Maven (3.9+):** Required for backend build management. *(Needs PATH configuration in Phase 0)*
- **Node.js (18+ / 20+) & npm:** Required for React frontend build with Vite. *(npm 11.19.0 detected)*
- **PostgreSQL (15+ / 16+):** Relational database engine. *(Needs instance setup & connection config in Phase 0)*
- **Python (3.10+):** Required later for the separate AI assistance service in Phase 8.

### 6.2 Key Software Libraries
- **Backend:** Spring Boot Starter Web, Spring Boot Starter Data JPA, Spring Boot Starter Security, Spring Boot Starter Validation, Flyway Core, PostgreSQL JDBC Driver, Lombok, Springdoc OpenAPI UI, JUnit 5, Mockito.
- **Frontend:** React, React DOM, TypeScript, Vite, React Router, TanStack Query / Axios, Vitest, React Testing Library, Tailwind CSS / UI library.

### 6.3 External Services (Future Integrations)
- Map / Navigation providers (OpenStreetMap / Google Maps).
- Notification gateways (SMTP Email service, SMS provider).
- Object Storage (S3-compatible / local secure directory for prototype documents).
- ABDM (Ayushman Bharat Digital Mission) Registries (HFR, HPR, ABHA) for exploratory research.

---

## 7. Unresolved Assumptions & Open Questions

From Section 28 of the specification, several key operational parameters remain open:
1. **Target Region:** Which city or geographic area will host the initial pilot evaluation?
2. **Pilot Facility Partner:** Which specific hospital or clinic will cooperate for the first controlled deployment?
3. **Provider Data Ingestion:** Will initial provider directories be keyed in manually by administrators or imported via structured facility feeds?
4. **Verification Authority:** Which administrative role or entity will execute provider qualification verification?
5. **Booking Confirmation Paradigm:** Will the target pilot facility require manual doctor confirmation for each appointment or automated instant confirmation?
6. **Language Prioritization:** Which Indian languages beyond English (e.g., Hindi, Marathi, Kannada) will be prioritized first in the UI localization bundle?
7. **Document Upload in Demo:** Should file upload to object storage be active in the first phase demo or restricted to metadata records?

---

## 8. Identified Inconsistencies & Architectural Conflicts

1. **Monolith vs. External Python AI Service:**
   - *Conflict:* Section 8.1 emphasizes a "Modular Monolith" to prevent microservice complexity. However, Section 7.5 and Section 8.2 introduce an external Python service for AI assistance.
   - *Resolution Note:* The primary business system remains a pure Spring Boot modular monolith. The AI component is treated as an optional auxiliary service (adapter pattern via REST), ensuring the core platform can function completely independently if the AI service is offline.
2. **Appointment Slot Representation (Dynamic vs. Persistent):**
   - *Ambiguity:* The specification introduces `ProviderAvailability` (recurring schedules) and `AppointmentSlot` (discrete bookable units).
   - *Resolution Note:* In Phase 4, the data architecture will need to determine whether slots are generated as batch records ahead of time (e.g. 30 days rolling) or dynamically calculated from availability rules and materialized upon booking reservation.
3. **Documentation Layout Alignment:**
   - *Discrepancy:* Section 9 omitted `build-reports/` and `DEVELOPMENT_TRACKER.md` from the `docs/` tree.
   - *Resolution Note:* Both have been integrated cleanly into `docs/` as explicitly directed by the project setup guidelines.

---

## 9. Conclusion & Next Steps

Initialization and review are complete. No application code has been generated. The documentation tree and tracking records are established. The workspace is ready for **Phase 0 — Project Foundation** upon user directive.
