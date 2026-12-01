# SwasthyaPath V1 — Development Roadmap and Continuation Handover

**Project:** SwasthyaPath  
**Repository:** `SwasthyaPath_V1`  
**Document:** Future Development Roadmap and Developer Handover  
**Baseline:** V1 Initial Working Prototype  
**Status:** Prototype completed; further engineering and validation required  
**Audience:** Incoming developers, contributors, technical reviewers and project maintainers

---

# 1. Purpose of This Document

This document establishes the development direction for SwasthyaPath beyond its initial V1 prototype.

The purpose is to ensure that the next developer does not have to reconstruct the project's history, architectural intentions, existing implementation or unfinished requirements independently.

It explains:

- Why SwasthyaPath was started.
- What the initial prototype was intended to accomplish.
- What has been implemented in V1.
- What has been verified during the initial launch.
- What remains incomplete, partially implemented or unverified.
- Where development should resume.
- What is required to move from an early prototype towards a secure, reliable and production-ready healthcare navigation and coordination platform.

**This document is a continuation roadmap, not an instruction to rewrite the existing project.**

The existing codebase is the starting point. Incoming developers must understand and evaluate it before making architectural or implementation changes.

# 2. Project Vision

SwasthyaPath is a healthcare navigation and patient coordination platform intended to make it easier for people to discover appropriate healthcare professionals, identify relevant specialties, explore healthcare facilities, understand genuine appointment availability and coordinate consultations.

The platform is intended to address practical difficulties patients face while navigating healthcare services.

The long-term objective is to provide a unified platform connecting:

- Patients.
- Doctors and healthcare professionals.
- Clinics and hospitals.
- Healthcare facility administrators.
- Platform administrators.

The platform should help patients navigate healthcare services without replacing the clinical judgement of healthcare professionals.

## 2.1 Fundamental Principles

The following principles must remain central throughout development.

1. Healthcare professionals retain responsibility for diagnosis, treatment and clinical decisions.
2. SwasthyaPath is a navigation and coordination platform, not an autonomous diagnostic or treatment system.
3. Provider credentials must be verifiable.
4. Provider discovery must remain neutral and must not equate popularity or paid promotion with clinical competence.
5. Appointment availability must reflect actual provider schedules and booking state.
6. Patient information must be protected through appropriate security and privacy controls.
7. AI functionality must remain restricted to approved assistance tasks.
8. All development and demonstration work must use synthetic data.

# 3. V1 Baseline — What Exists Today

The initial V1 prototype has been generated and integrated using AI-assisted development.

It uses a modular monolithic architecture rather than a distributed microservices architecture for the main application.

## 3.1 Technology Stack

| Component | Current implementation |
|---|---|
| Backend | Java 21 |
| Backend framework | Spring Boot 3.4.3 |
| Build system | Maven |
| Persistence | Spring Data JPA / Hibernate |
| Database | PostgreSQL |
| Database migrations | Flyway |
| Backend security | Spring Security and JWT |
| Backend testing | JUnit 5, Mockito and integration tests |
| Frontend | React 19 |
| Frontend language | TypeScript |
| Frontend tooling | Vite |
| AI service | Python FastAPI, optional |
| Main architecture | Modular monolith |

The existing stack should be preserved unless a documented technical evaluation establishes a compelling reason to change it.

## 3.2 Existing Backend Modules

The documented backend structure contains the following modules:

- `identity`
- `provider`
- `clinic`
- `discovery`
- `appointment`
- `document`
- `notification`
- `journey`
- `ai`
- `security`
- `common`

These modules represent the foundation of the intended application.

## 3.3 Database Baseline

The initial database structure is managed through Flyway migrations V1–V5.

The documented schema includes:

| Migration | Responsibility |
|---|---|
| V1 | Audit infrastructure |
| V2 | Identity, users, roles and refresh tokens |
| V3 | Specialties, facilities, provider profiles, qualifications, registrations and associations |
| V4 | Provider schedules, availability, blocked dates, appointment slots and appointments |
| V5 | Patient documents and notifications |

The documented schema contains 18 application tables.

Developers must inspect the actual migration files and current database state before changing the schema.

Do not manually recreate tables already managed by Flyway.

## 3.4 Initial Verification Results

The following results were obtained during the V1 launch process:

| Verification | Result |
|---|---|
| PostgreSQL 18 startup | Successful |
| Development database creation | Successful |
| Backend compilation | Successful |
| Backend automated tests | 28 passed |
| Backend test failures | 0 |
| Backend test errors | 0 |
| Spring Boot startup | Successful |
| Frontend development server | Successful |
| Patient dashboard rendering | Observed |
| Patient login/logout | Observed working |

The backend test command used was:

`mvn -f backend/pom.xml clean test`

The application was launched locally with PostgreSQL and the React development server.

These results establish a useful initial baseline. They do not constitute a complete security audit, production-readiness assessment or end-to-end verification of every application workflow.

# 4. Current Prototype Assessment

The V1 interface provides a basic patient-facing experience.

The observed patient dashboard includes:

- SwasthyaPath navigation.
- Specialty directory navigation.
- Provider discovery navigation.
- Search assistant navigation.
- Patient dashboard.
- Appointment navigation.
- Settings.
- Login/logout controls.
- Upcoming consultation section.

However, the current experience remains a basic prototype.

During the initial manual review, the following limitations were observed:

1. Provider discovery did not return usable consultant records in the tested experience.
2. There was no clearly accessible, complete doctor-facing onboarding and login experience in the observed interface.
3. Provider-side functionality requires further inspection and validation.
4. The application currently lacks sufficient realistic synthetic provider and facility records for meaningful discovery demonstrations.
5. Multiple workflows have not yet been independently validated from beginning to end.
6. The visual design is functional but remains at an initial prototype level.

These observations should be treated as the initial review findings, not as proof that every corresponding backend implementation is absent.

The next developer must compare the frontend, backend controllers, services, repositories, database records and API responses to establish the exact implementation status.

# 5. Development Continuation Strategy

The next development phase should proceed in controlled stages.

Do not attempt to implement every remaining feature simultaneously.

Recommended order:

1. Existing codebase audit and baseline documentation.
2. Identity, registration and authentication completion.
3. Provider onboarding and profile management.
4. Facility administration and management.
5. Synthetic data and verification workflows.
6. Provider and facility discovery.
7. Scheduling and appointment management.
8. Patient document and notification workflows.
9. AI navigation assistance validation.
10. Frontend experience and accessibility improvements.
11. Security, privacy and reliability engineering.
12. Integration, performance, deployment and production-readiness assessment.

Each stage should have its own development report, tests and acceptance criteria.

# 6. Module-by-Module Continuation Plan

## Module 01 — Identity, Authentication and Authorization

**Existing module:** `backend/src/main/java/com/swasthyapath/identity/`

### Original starting requirement

Establish a secure identity system supporting different categories of application users.

The intended roles are:

- PATIENT
- DOCTOR
- CLINIC_ADMIN
- HOSPITAL_ADMIN
- PLATFORM_ADMIN

### Work documented as implemented in V1

- Spring Security foundation.
- JWT-based authentication.
- BCrypt password handling.
- Role-based access control.
- User and role database structures.
- Refresh token database structure.
- Patient-facing registration and login experience.

### Work remaining

1. Perform a complete authentication and authorization audit.
2. Verify registration for every permitted user category.
3. Establish a clear doctor onboarding process.
4. Implement and validate role-specific login and navigation experiences.
5. Verify access and refresh token lifecycle.
6. Validate refresh token rotation and revocation behaviour.
7. Implement secure account recovery and password reset.
8. Implement email verification where required.
9. Validate logout and session invalidation.
10. Prevent privilege escalation and unauthorized role assignment.
11. Establish administrative account provisioning procedures.
12. Review account lockout, brute-force protection and authentication rate limits.

### Where the next developer begins

Start by inspecting the existing identity entities, DTOs, repositories, services, controllers, JWT filters and frontend authentication components.

Trace a complete patient registration and login workflow.

Then trace a doctor registration and login workflow.

Do not create a second authentication system if the existing one can be completed safely.

### Completion criteria

- All permitted user categories have clearly defined onboarding processes.
- Role-specific access is enforced by the backend, not merely hidden in the frontend.
- Token lifecycle and logout behaviour are verified.
- Unauthorized role changes are prevented.
- Authentication and authorization tests cover positive and negative cases.

---

## Module 02 — Healthcare Provider Management

**Existing module:** `backend/src/main/java/com/swasthyapath/provider/`

### Original starting requirement

Allow healthcare professionals to establish their profiles, maintain professional information and participate in the platform's provider directory.

### Work documented as implemented in V1

The database and backend architecture include structures for:

- Provider profiles.
- Provider qualifications.
- Professional registrations.
- Provider-specialty associations.
- Provider-facility associations.
- Verification status.

The setup guide also describes provider registration and profile creation through the provider portal.

### Work remaining

1. Complete the doctor-facing onboarding experience.
2. Implement comprehensive provider profile creation and editing.
3. Capture professional qualifications.
4. Capture registration authority and registration number.
5. Capture professional experience and relevant specializations.
6. Support multiple specialties where appropriate.
7. Support associations with multiple healthcare facilities.
8. Implement profile completeness validation.
9. Implement document submission for professional verification.
10. Provide a provider dashboard.
11. Allow providers to manage their schedules and availability.
12. Provide clear verification and rejection status.
13. Maintain an audit history of profile and verification changes.

### Where the next developer begins

Inspect the existing provider entities, services, controllers, DTOs and frontend components.

Verify whether provider self-registration actually creates the required profile and whether the doctor can subsequently access the provider dashboard.

Compare the existing implementation with the original provider requirements.

### Completion criteria

- A doctor can register and complete an appropriate profile.
- A doctor can securely maintain permitted profile information.
- Qualifications and registration information can be submitted.
- Verification status is visible.
- Provider information can be used by the discovery module.
- Unauthorized users cannot modify another provider's profile.

---

## Module 03 — Healthcare Facility and Clinic Management

**Existing module:** `backend/src/main/java/com/swasthyapath/clinic/`

### Original starting requirement

Provide a structured representation of healthcare facilities, including hospitals and clinics, and associate healthcare professionals with the facilities where they practise.

### Work documented as implemented in V1

The database includes:

- Healthcare facilities.
- Provider-facility associations.
- Facility administration roles.
- Facility-related appointment and scheduling relationships.

### Work remaining

1. Complete facility registration.
2. Implement facility profile management.
3. Capture facility name, address, contact details and location.
4. Support facility type classification.
5. Support facility operating hours.
6. Associate doctors with facilities.
7. Allow administrators to manage permitted facilities.
8. Implement facility verification.
9. Establish facility ownership and administrative authorization.
10. Support multiple branches under appropriate organizational relationships.
11. Maintain facility change history.
12. Validate facility information before publishing it.

### Where the next developer begins

Inspect the existing clinic entities, facility repositories, controllers and authorization rules.

Verify whether facility administrators can access only the facilities assigned to them.

Complete the frontend facility administration experience without duplicating existing backend functionality.

### Completion criteria

- Facilities can be created and maintained through authorized workflows.
- Providers can be associated with appropriate facilities.
- Facility administrators have restricted access.
- Facility information can be used reliably by provider discovery and appointment scheduling.

---

## Module 04 — Credential Verification and Administrative Governance

**Existing module:** Provider verification functionality and `PLATFORM_ADMIN` authorization.

### Original starting requirement

Prevent unverified or falsely represented professionals from appearing as verified healthcare providers.

### Work documented as implemented in V1

- Verification status is represented in the provider domain.
- The setup guide documents an administrative provider verification endpoint.
- Providers cannot verify themselves.

### Work remaining

1. Establish a documented verification workflow.
2. Define acceptable professional registration evidence.
3. Validate registration information through appropriate authoritative sources and procedures.
4. Implement administrative review queues.
5. Implement approval, rejection and resubmission workflows.
6. Record the reviewer and decision timestamp.
7. Maintain verification audit history.
8. Define expiration and re-verification procedures where applicable.
9. Prevent unverified profiles from being presented as verified.
10. Establish a process for reporting inaccurate professional information.

### Where the next developer begins

Inspect the current verification endpoint and its authorization rules.

Determine whether it is only a status-changing API or part of a complete administrative workflow.

The next implementation must distinguish between submitted credentials, under-review credentials, verified credentials and rejected credentials.

### Completion criteria

- Verification is performed by authorized reviewers.
- Verification decisions are auditable.
- Users cannot manipulate their own verification status.
- Only appropriately verified providers receive verified status in public-facing discovery.

---

## Module 05 — Specialty Directory and Provider Discovery

**Existing module:** `backend/src/main/java/com/swasthyapath/discovery/`

### Original starting requirement

Help patients discover healthcare professionals according to relevant clinical specialties and practical location requirements.

### Work documented as implemented in V1

- Specialty data and provider discovery architecture.
- Twelve clinical specialties documented as seeded in the initial implementation.
- Discovery endpoints and frontend navigation.
- Neutral, non-sponsored provider search as an architectural principle.
- AI-assisted query structuring with deterministic fallback behaviour.

### Work remaining

1. Verify that all specialty records are actually present after database migration.
2. Add and validate synthetic provider records.
3. Verify that provider profiles are correctly associated with specialties.
4. Implement reliable specialty filtering.
5. Implement city and location filtering.
6. Implement facility-based filtering.
7. Implement verification-status filtering.
8. Improve search results and pagination.
9. Support useful provider profile summaries.
10. Display facility associations.
11. Display accurate schedule availability.
12. Improve empty-state and no-result experiences.
13. Add tests for search accuracy and authorization.
14. Avoid ranking professionals by popularity or paid promotion.

### Where the next developer begins

This is one of the first modules to investigate after provider onboarding.

Start by examining:

- Specialty database records.
- Provider database records.
- Provider-specialty relationships.
- Discovery repositories.
- Search service implementation.
- Discovery API responses.
- Frontend provider search pages.

The initial browser review did not produce useful consultant results.

Determine whether this is caused by missing provider data, incomplete associations, filtering logic, backend API issues or frontend integration.

Do not solve an empty database by inventing real-world doctors or credentials.

### Completion criteria

- Patients can find appropriate synthetic or properly verified provider records.
- Specialty and location filters work correctly.
- Provider profiles display accurate information.
- Search results do not misrepresent verification status.
- Empty search results are handled clearly.

---

## Module 06 — Scheduling and Appointment Management

**Existing module:** `backend/src/main/java/com/swasthyapath/appointment/`

### Original starting requirement

Provide a reliable appointment coordination system connecting patients, providers and healthcare facilities.

### Work documented as implemented in V1

The database architecture includes:

- Provider schedules.
- Date-specific availability.
- Blocked dates.
- Appointment slots.
- Appointments.
- Appointment status history.

The setup guide documents pessimistic locking for concurrent booking protection.

### Work remaining

1. Complete provider schedule management.
2. Implement recurring weekly availability.
3. Implement date-specific availability.
4. Support provider leave and blocked dates.
5. Generate appointment slots correctly.
6. Support facility-specific scheduling.
7. Validate appointment duration and working hours.
8. Implement patient booking confirmation.
9. Implement cancellation with a recorded reason.
10. Restore availability correctly after cancellation.
11. Implement rescheduling.
12. Prevent overlapping appointments.
13. Test simultaneous booking requests.
14. Implement appointment status transition rules.
15. Introduce reminder scheduling and delivery.
16. Establish clear handling of failed or abandoned bookings.

### Where the next developer begins

Inspect the existing scheduling entities, booking service, transaction boundaries and locking implementation.

Test two or more concurrent booking attempts for the same slot.

Verify that appointment status history is maintained and that cancelled appointments do not leave slots permanently unavailable.

### Completion criteria

- Patients can book only genuinely available slots.
- Concurrent booking cannot result in double-booking.
- Providers can manage their availability.
- Cancellation and rescheduling behave consistently.
- Every appointment transition is auditable.

---

## Module 07 — Patient Experience and Dashboard

**Frontend area:** `frontend/src/`

### Original starting requirement

Provide patients with a clear interface for navigating the platform and managing their healthcare coordination activities.

### Work observed in V1

The initial patient dashboard renders and includes:

- Navigation.
- Specialty directory.
- Provider discovery.
- Search assistant.
- Appointment section.
- Settings.
- Login/logout controls.

The patient login/logout workflow was observed working during the initial manual launch.

### Work remaining

1. Improve patient registration and onboarding.
2. Improve patient profile management.
3. Improve dashboard information architecture.
4. Integrate discovery with actual provider records.
5. Improve provider profile pages.
6. Improve facility information presentation.
7. Improve appointment booking and confirmation.
8. Improve appointment history and cancellation.
9. Integrate patient document management.
10. Display relevant notifications.
11. Improve responsive layouts for mobile devices.
12. Improve accessibility and keyboard navigation.
13. Add useful loading, error and empty states.
14. Improve frontend validation and API error handling.
15. Perform usability testing with representative users.

### Where the next developer begins

Start with the existing patient routes, authentication state, dashboard components and API client.

Do not redesign the entire frontend before identifying which components already work.

Prioritize completing the patient discovery-to-booking journey before cosmetic changes.

### Completion criteria

- A patient can register, log in and maintain an account.
- A patient can discover providers and facilities.
- A patient can view relevant availability.
- A patient can book and manage appointments.
- The interface remains usable on supported screen sizes.

---

## Module 08 — Provider and Facility Administration Dashboards

**Frontend areas:** Existing provider and facility portal components, subject to source-code verification.

### Original starting requirement

Provide different working environments for healthcare professionals and facility administrators.

### Work documented in V1

The setup guide describes:

- Provider portal.
- Provider dashboard.
- Facility dashboard.
- Facility administrator roles.
- Provider schedule management.
- Facility appointment management.

However, the initial browser review did not establish a complete and accessible doctor-facing experience.

### Work remaining

1. Verify all provider dashboard routes.
2. Complete doctor authentication and onboarding navigation.
3. Build provider profile management screens.
4. Build provider schedule management screens.
5. Display upcoming appointments.
6. Display appointment history.
7. Implement facility administrator dashboards.
8. Support facility management operations.
9. Support provider-facility associations.
10. Restrict dashboard functionality according to role and ownership.
11. Improve dashboard error and empty states.
12. Verify frontend and backend authorization consistency.

### Where the next developer begins

Inspect the frontend route configuration and search for existing provider and facility dashboard components.

Compare the documented routes with actual browser behaviour.

Verify every role using separate test accounts.

### Completion criteria

- Doctors have a usable provider-facing portal.
- Facility administrators have a usable facility-facing portal.
- Each dashboard exposes only authorized operations.
- All dashboard data is obtained from the backend rather than hardcoded demonstration values.

---

## Module 09 — Patient Documents

**Existing module:** `backend/src/main/java/com/swasthyapath/document/`

### Original starting requirement

Provide a secure way for patients to organize and access their healthcare-related documents.

### Work documented as implemented in V1

- Patient document database structure.
- Owner-restricted document storage architecture.
- Local document storage path documented as `./storage/documents`.

### Work remaining

1. Inspect the current upload and retrieval implementation.
2. Implement or complete secure document upload.
3. Validate file types and sizes.
4. Validate file contents rather than trusting extensions.
5. Restrict document access to authorized owners.
6. Prevent path traversal and unauthorized file retrieval.
7. Implement document metadata management.
8. Support document deletion and retention rules.
9. Introduce secure object storage for deployment.
10. Implement encryption at rest and appropriate encryption in transit.
11. Add audit logging for document access.
12. Define backup and recovery procedures.

### Where the next developer begins

Inspect document controllers, storage services, authorization checks and file handling.

Test attempts by another patient to access a document.

The local development storage implementation must not automatically be considered suitable for production.

### Completion criteria

- Documents are uploaded and retrieved securely.
- Access is owner-restricted.
- File validation is enforced.
- Production storage, retention and recovery controls are documented and implemented.

---

## Module 10 — Notifications

**Existing module:** `backend/src/main/java/com/swasthyapath/notification/`

### Original starting requirement

Keep users informed about relevant platform activities and appointment changes.

### Work documented as implemented in V1

- Notification database structure.
- In-app notification architecture.
- External notification channel interfaces documented.

### Work remaining

1. Complete notification generation for important events.
2. Implement read/unread state.
3. Add appointment confirmation notifications.
4. Add cancellation and rescheduling notifications.
5. Add provider-side notifications.
6. Introduce appropriate email integration.
7. Evaluate SMS or other notification channels where justified.
8. Implement retry and failure handling.
9. Prevent duplicate notifications.
10. Respect user notification preferences.
11. Protect sensitive healthcare information in notification content.

### Where the next developer begins

Inspect existing notification entities, services and interfaces.

Determine which channels are genuinely implemented and which are only abstractions.

### Completion criteria

- Important events generate appropriate notifications.
- Notification delivery failures are handled.
- User preferences are respected.
- Sensitive information is not unnecessarily exposed.

---

## Module 11 — Journey Planning and Facility Location

**Existing module:** `backend/src/main/java/com/swasthyapath/journey/`

### Original starting requirement

Help patients coordinate practical travel to selected healthcare facilities.

### Work documented as implemented in V1

The setup guide documents facility location and external map links.

### Work remaining

1. Validate facility address and geographic information.
2. Improve map-link generation.
3. Support reliable location display.
4. Evaluate external mapping integrations.
5. Provide route links where supported.
6. Clearly distinguish estimated travel information from confirmed information.
7. Avoid exposing patient location without appropriate consent.
8. Test behaviour when facility coordinates or addresses are missing.

### Where the next developer begins

Inspect the existing journey service and frontend integration.

Keep the first implementation focused on useful facility location and external navigation links rather than building a custom routing engine.

### Completion criteria

- Patients can locate selected facilities.
- Map links point to the correct destination.
- Location information is validated and presented transparently.

---

## Module 12 — AI Navigation Assistance

**Existing areas:** `backend/src/main/java/com/swasthyapath/ai/` and `ai-service/`

### Original starting requirement

Provide constrained assistance for structuring healthcare navigation queries and explaining relevant specialties.

The AI component must not replace clinical judgement.

### Work documented as implemented in V1

- Optional Python FastAPI service.
- Backend AI client.
- Safety validation and fallback architecture.
- Specialty explanation and query structuring scope.
- No direct AI-service database access.
- Deterministic fallback when AI is disabled or unavailable.

### Work remaining

1. Audit all AI input and output validation.
2. Validate allowed request and response schemas.
3. Restrict the AI service to approved tasks.
4. Test prompt injection and malicious input handling.
5. Ensure AI responses cannot bypass provider verification.
6. Prevent AI from modifying appointments or credentials.
7. Improve handling of ambiguous healthcare queries.
8. Make uncertainty and limitations visible.
9. Test unavailable-service fallback behaviour.
10. Evaluate privacy and data minimization.
11. Add monitoring and error handling.
12. Establish a formal evaluation dataset using synthetic examples.

### Where the next developer begins

Inspect the backend AI client, safety validator, Python FastAPI routes and fallback logic.

Do not expand AI responsibilities into diagnosis, treatment recommendations, prescribing or autonomous clinical decision-making.

### Completion criteria

- AI is optional and isolated.
- Its allowed tasks are clearly enforced.
- Unsafe or out-of-scope requests are handled appropriately.
- The main application continues working if the AI service is unavailable.
- AI assistance never substitutes for qualified medical professionals.

---

## Module 13 — Security, Privacy and Auditability

**Existing areas:** `security/`, `identity/`, `common/` and supporting modules.

### Original starting requirement

Establish a secure foundation for an application that may eventually handle sensitive healthcare-related information.

### Work documented as implemented in V1

- Spring Security.
- JWT authentication.
- BCrypt password hashing.
- Role-based access control.
- Audit infrastructure.
- Owner-restricted document architecture.
- Environment-based secrets configuration.

### Work remaining

1. Conduct an independent security review.
2. Review every API endpoint for authorization gaps.
3. Validate object-level access control.
4. Introduce authentication rate limiting.
5. Review refresh token security.
6. Harden browser session handling.
7. Evaluate HttpOnly, Secure and SameSite cookie-based session strategies.
8. Implement appropriate CSRF protections for the chosen authentication architecture.
9. Validate CORS configuration.
10. Review input validation and output encoding.
11. Protect against SQL injection and other common application vulnerabilities.
12. Review file upload security.
13. Introduce encryption and key management procedures.
14. Improve audit event coverage.
15. Establish secret rotation procedures.
16. Define data retention and deletion policies.
17. Establish backup and disaster recovery procedures.
18. Perform dependency and vulnerability scanning.

### India-specific legal and regulatory review

Before real-world deployment, obtain qualified legal, privacy and security advice concerning applicable requirements, including:

- Digital Personal Data Protection Act and applicable rules.
- Relevant healthcare-sector privacy and security requirements.
- ABDM ecosystem requirements if integration is pursued.
- Health Facility Registry and Healthcare Professionals Registry integration requirements, if applicable.
- Applicable professional registration verification procedures.
- Telemedicine and medical-device boundaries, where relevant.

Do not assume that technical implementation alone establishes regulatory compliance.

### Completion criteria

- A documented threat model exists.
- Security findings are addressed or formally accepted.
- Access control is tested.
- Sensitive data is protected.
- Legal and privacy obligations have been assessed.
- Independent security review has been completed before production use.

---

## Module 14 — Testing and Quality Assurance

### Starting point

The V1 backend reports 28 automated tests passing.

The frontend has documented build and lint commands.

The current test results are an initial baseline, not sufficient evidence of production readiness.

### Work remaining

1. Review existing tests for meaningful coverage.
2. Expand unit tests.
3. Expand integration tests.
4. Add frontend component tests.
5. Add end-to-end browser tests.
6. Test complete patient registration and login.
7. Test complete doctor onboarding.
8. Test facility administration.
9. Test provider verification.
10. Test discovery with realistic synthetic datasets.
11. Test appointment concurrency.
12. Test document ownership and access isolation.
13. Test all role-based authorization boundaries.
14. Test failure and recovery scenarios.
15. Add performance and load testing.
16. Add security testing.
17. Introduce continuous integration.
18. Define regression testing requirements.

### Where the next developer begins

Start by examining the existing 28 backend tests and identifying which requirements they genuinely cover.

Do not inflate test counts with trivial assertions.

Create a requirement-to-test mapping so that important business workflows can be traced to actual verification.

### Completion criteria

- Important business workflows have automated coverage.
- Authorization and data-isolation tests are present.
- Concurrent booking is tested.
- Frontend and backend integration is tested.
- CI executes required checks on every relevant change.

---

## Module 15 — Frontend Design, Accessibility and User Experience

### Starting point

The initial React application renders a simple patient dashboard and navigation structure.

### Work remaining

1. Establish consistent design tokens and reusable components.
2. Improve typography, spacing and visual hierarchy.
3. Improve patient dashboard layout.
4. Design complete provider and facility dashboards.
5. Improve discovery result cards.
6. Improve provider profile presentation.
7. Improve booking flow usability.
8. Improve responsive mobile layouts.
9. Implement accessible forms and navigation.
10. Ensure meaningful keyboard interaction.
11. Improve screen-reader support.
12. Improve loading and error presentation.
13. Test with users representative of the intended audience.
14. Avoid visual complexity that makes healthcare navigation harder.

### Where the next developer begins

Build upon existing React components and routing.

Prioritize usability and completion of real workflows over decorative redesign.

### Completion criteria

- The application is usable across supported screen sizes.
- Important workflows are understandable.
- Accessibility requirements are tested.
- Visual design remains consistent across user roles.

---

## Module 16 — Deployment, Monitoring and Operations

### Starting point

V1 is a locally running development application.

The current documented launch process uses separate local services for PostgreSQL, Spring Boot and React.

The repository does not currently document a Docker-based deployment setup.

### Work remaining

1. Define development, staging and production environments.
2. Introduce reproducible deployment configuration.
3. Evaluate Docker and containerization.
4. Establish production database provisioning.
5. Establish secure environment-variable and secret management.
6. Configure HTTPS and TLS.
7. Configure production reverse proxy and routing.
8. Establish database backups.
9. Establish restore testing.
10. Introduce centralized logging.
11. Introduce application monitoring.
12. Introduce health and readiness checks.
13. Establish error reporting.
14. Define deployment rollback procedures.
15. Establish CI/CD.
16. Define infrastructure scaling requirements.
17. Test production-like deployments.

### Where the next developer begins

Document the current local deployment topology first.

Then prepare a reproducible staging environment before considering a public production release.

### Completion criteria

- Deployment is reproducible.
- Secrets are managed securely.
- Monitoring and logging are available.
- Backup and recovery are tested.
- Rollback procedures exist.
- Production infrastructure has been reviewed.

# 7. Suggested Development Milestones

The following milestones provide a practical implementation order.

| Milestone | Focus | Expected result |
|---|---|---|
| M0 | Codebase audit | Accurate inventory of existing functionality and gaps |
| M1 | Identity and roles | Complete user onboarding and secure role separation |
| M2 | Providers and facilities | Complete professional and facility management |
| M3 | Verification | Auditable credential verification |
| M4 | Discovery | Useful provider and specialty search |
| M5 | Scheduling | Reliable appointment lifecycle |
| M6 | User portals | Patient, doctor and facility experiences |
| M7 | Supporting modules | Documents, notifications and journey coordination |
| M8 | AI validation | Safe, constrained navigation assistance |
| M9 | Security and QA | Security review and comprehensive testing |
| M10 | Deployment | Reproducible staging and production infrastructure |
| M11 | Pilot readiness | Operational, legal, privacy and clinical governance review |

Milestones may be adjusted after the initial codebase audit. Dependencies must be respected.

# 8. Mandatory First Task for the Incoming Developer

Before implementing new features, the incoming developer must complete a baseline audit.

## 8.1 Inspect the repository

Review:

- `README.md`
- `SwasthyaPath_Project_Specification_V1.md`
- `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.md`
- `docs/DEVELOPMENT_TRACKER.md`
- `docs/build-reports/`
- Backend source code.
- Frontend source code.
- Database migration files.
- Existing tests.
- Environment example files.

## 8.2 Establish the real implementation status

For every module in this roadmap, classify functionality as:

- **Implemented and verified**
- **Implemented but not fully verified**
- **Partially implemented**
- **Documented but not implemented**
- **Not implemented**
- **Requires architectural review**

Use source code, database state, API behaviour and actual tests as evidence.

Do not mark a feature complete merely because a class, endpoint or frontend component exists.

## 8.3 Produce a baseline audit report

Create:

`docs/build-reports/12_V1_BASELINE_CODEBASE_AUDIT.md`

The report must include:

1. Repository and architecture overview.
2. Existing module inventory.
3. Database and migration assessment.
4. Backend endpoint inventory.
5. Frontend route and component inventory.
6. Authentication and authorization assessment.
7. Automated test assessment.
8. Manual workflow assessment.
9. Missing and incomplete functionality.
10. Security and privacy concerns.
11. Known technical debt.
12. Prioritized next implementation tasks.

The report must identify what has actually been verified and what remains unknown.

## 8.4 Establish the next development starting point

After the audit, update:

`docs/DEVELOPMENT_TRACKER.md`

Create a detailed next-phase implementation plan.

Do not begin a broad rewrite before this assessment is complete.

# 9. Development Rules for All Future Contributors

The following rules should guide future development.

### Architecture

- Preserve the modular monolith unless a justified architecture decision establishes otherwise.
- Keep module responsibilities clear.
- Avoid unnecessary cross-module coupling.
- Use explicit service and repository boundaries.
- Avoid introducing microservices without a demonstrated need.

### Database

- Use Flyway for schema changes.
- Never silently modify previously applied migration files.
- Create new versioned migrations for schema changes.
- Preserve data integrity and relational constraints.
- Test migrations against the supported database version.

### Backend

- Validate all incoming requests.
- Enforce authorization on the backend.
- Keep business rules in the appropriate service layer.
- Use transactions for multi-step business operations.
- Document API contracts.
- Maintain consistent error responses.

### Frontend

- Use TypeScript appropriately.
- Reuse existing components where practical.
- Avoid hardcoded production-like data.
- Handle API failures.
- Keep user-role navigation consistent with backend permissions.

### Testing

- Run backend tests before committing.
- Run frontend build and lint checks.
- Add tests for new functionality.
- Test failure scenarios, not only successful paths.
- Never claim tests passed without executing them.

### AI-assisted development

AI-generated code must be reviewed and understood.

Developers must not blindly accept large code changes.

Each development phase should be reviewed, tested and documented before moving to the next phase.

### Documentation

Every meaningful development milestone should produce:

- An updated development tracker.
- A phase-specific report.
- Relevant API or architecture documentation.
- Database documentation when schema changes occur.
- Updated setup instructions when launch requirements change.

# 10. Production Readiness — What It Actually Means

Completing the listed features does not automatically make SwasthyaPath production-ready.

A production release must satisfy several independent requirements.

## 10.1 Functional readiness

- Patient workflows are complete.
- Provider workflows are complete.
- Facility workflows are complete.
- Discovery works with trustworthy data.
- Appointment booking is reliable.
- Supporting modules operate correctly.

## 10.2 Technical readiness

- Architecture has been reviewed.
- Database integrity is validated.
- API behaviour is documented.
- Integration and regression tests pass.
- Performance requirements are established.
- Failure recovery has been tested.

## 10.3 Security and privacy readiness

- Authentication and authorization have been independently reviewed.
- Sensitive information is appropriately protected.
- Storage and transmission security are validated.
- Backup and deletion policies exist.
- Threat modelling and security testing are complete.
- Applicable legal and regulatory requirements have been reviewed.

## 10.4 Operational readiness

- Production infrastructure is available.
- Monitoring and alerting are configured.
- Backups and recovery are tested.
- Incident response procedures exist.
- Deployment and rollback procedures are documented.
- Responsible operational ownership is established.

## 10.5 Healthcare governance readiness

- Provider verification procedures are established.
- Healthcare professionals retain clinical responsibility.
- AI boundaries are enforced.
- Patient-facing information is accurate and appropriately qualified.
- Real-world pilot approval and oversight are established.

**Production readiness must be demonstrated through evidence, not declared through completion of a feature checklist.**

# 11. Data and Demonstration Policy

Until appropriate reviews and approvals are complete:

- Use synthetic patient records.
- Use synthetic provider profiles.
- Use clearly labelled demonstration facilities.
- Never upload real patient documents.
- Never use real patient contact information.
- Never expose actual credentials in examples.
- Never represent fabricated provider credentials as genuine verification.

Any future real-world data onboarding must have appropriate consent, privacy, security and legal controls.

# 12. Suggested Future Folder Structure

As development progresses, maintain a clear documentation structure.

```text
docs/
│
├── guides/
│   ├── SwasthyaPath_Setup_and_Launch_Guide_V1.md
│   └── SwasthyaPath_Setup_and_Launch_Guide_V1.pdf
│
├── architecture/
│   ├── SYSTEM_ARCHITECTURE.md
│   └── MODULE_ARCHITECTURE.md
│
├── api/
│   └── API_DOCUMENTATION.md
│
├── database/
│   └── DATABASE_SCHEMA.md
│
├── security/
│   └── SECURITY_AND_PRIVACY_REVIEW.md
│
├── upcoming-work/
│   └── README.md
│
├── build-reports/
│   ├── 00_...md
│   ├── ...
│   └── 12_V1_BASELINE_CODEBASE_AUDIT.md
│
└── DEVELOPMENT_TRACKER.md
```

This is a suggested structure. Preserve existing files and directories rather than creating duplicates.

# 13. Final Handover Statement

SwasthyaPath V1 represents the initial technical implementation of the project vision.

It provides a working starting point with a Spring Boot backend, React frontend, PostgreSQL persistence, authentication foundation, modular application structure and an optional AI service.

The initial local launch and backend automated test suite have been verified. However, the application remains an early-stage prototype. The complete provider experience, meaningful discovery data, end-to-end workflows, security hardening, operational infrastructure and production governance require further development and independent verification.

The next developer is expected to continue from the existing codebase, understand the initial implementation, identify its actual limitations and progressively complete the modules described in this roadmap.

**Do not treat this project as a blank-slate rewrite. Do not treat the prototype as a finished healthcare product.**

The objective is to evolve the existing foundation through careful engineering, transparent testing, responsible development and documented decisions.

The long-term goal is not simply to make the application look complete.

It is to build a dependable healthcare navigation and coordination platform that patients, healthcare professionals and facilities can responsibly use.

---

**Document status:** Initial V1 continuation roadmap  
**Maintainer:** SwasthyaPath project maintainers  
**Review requirement:** Update this document as implementation progresses and verified functionality changes.