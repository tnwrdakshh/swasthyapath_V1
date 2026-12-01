# SwasthyaPath
## Healthcare Navigation and Patient Coordination Platform

**Project Folder:** `SwasthyaPath_V1`  
**Document:** `SwasthyaPath_Project_Specification_V1.md`  
**Document Version:** 1.0  
**Status:** Preliminary Product and Technical Specification  
**Project Type:** Healthcare Technology / Patient Navigation / Provider Coordination  
**Initial Target Market:** India  
**Proposed Initial Deployment:** Controlled prototype with a potential single-hospital pilot  
**Backend:** Java + Spring Boot  
**Frontend:** React + TypeScript  
**Database:** PostgreSQL  
**Architecture:** Modular Monolith  

---

# 1. Executive Summary

SwasthyaPath is a healthcare navigation and patient coordination platform intended to simplify how people discover, access, and coordinate healthcare services.

For many patients, accessing healthcare is not simply a matter of finding a doctor. The process can involve several interconnected difficulties:

- Understanding which medical specialty is appropriate for their concern.
- Finding qualified and verified healthcare professionals.
- Identifying hospitals, clinics, and healthcare facilities.
- Knowing whether a particular provider is currently accepting appointments.
- Understanding consultation fees and other practical requirements.
- Travelling long distances to reach healthcare facilities.
- Avoiding unnecessary journeys caused by unavailable doctors or incorrect appointment information.
- Organising medical documents and appointment information.
- Managing follow-ups and subsequent consultations.

These difficulties can be particularly significant for people living in rural, remote, and underserved areas.

SwasthyaPath aims to bring these activities together through a unified digital platform.

The platform will connect patients, healthcare professionals, clinics, and hospitals through a shared backend system. It will provide a patient-facing interface for discovering healthcare services and coordinating appointments, alongside dedicated interfaces for healthcare providers and facility administrators.

The system may also use carefully constrained AI assistance to improve navigation, explain medical specialties, help users describe their requirements, and simplify access to structured information.

However, SwasthyaPath is not intended to diagnose diseases, prescribe medication, recommend treatment, or replace professional medical judgement.

**The primary objective is to improve access to healthcare services, not to automate the practice of medicine.**

The initial development objective is to establish a working prototype with a strong backend architecture, clear module boundaries, reliable data models, and an understandable frontend. The prototype will provide a foundation for technical review, developer collaboration, and a possible controlled hospital pilot.

It must not be represented as a clinically validated or production-ready healthcare system.

# 2. Vision and Objectives

## 2.1 Vision

To make healthcare services easier to discover, understand, access, and coordinate, regardless of where a patient lives.

SwasthyaPath should help patients navigate the healthcare system without attempting to replace the people who provide healthcare.

## 2.2 Primary objectives

1. Make qualified healthcare professionals easier to discover.
2. Help patients understand the roles of different medical specialties.
3. Provide reliable information about hospitals, clinics, and healthcare facilities.
4. Display trustworthy provider availability and appointment information.
5. Reduce unnecessary travel caused by inaccurate or incomplete information.
6. Simplify appointment booking, cancellation, and follow-up coordination.
7. Provide a structured location for organising patient documents.
8. Give healthcare professionals tools to manage their profiles and appointments.
9. Give clinics and hospitals administrative tools for managing their facilities and providers.
10. Introduce AI assistance only where it provides useful, controlled, and safe improvements.

## 2.3 Guiding principles

The development of SwasthyaPath must follow these principles:

- Patient welfare comes before commercial interests.
- Medical decisions remain with qualified healthcare professionals.
- Provider credentials must be verified.
- Appointment information must be based on actual scheduling data.
- Patient information must be protected.
- AI must not fabricate healthcare information.
- Popularity must not be presented as clinical competence.
- The system must be accessible to users with different levels of digital literacy.
- The architecture must support future expansion without unnecessary complexity.
- The project must remain transparent about its limitations.

# 3. Problem Statement

Healthcare access involves several separate activities that are often disconnected.

A patient may know that they need medical attention but may not know which specialist to approach.

For example, someone experiencing persistent knee discomfort may be uncertain whether to begin with a general physician, an orthopaedic specialist, or another healthcare professional.

Similarly, a person experiencing a skin-related concern may have difficulty distinguishing between general medical consultation and specialist dermatological care.

These examples are navigation problems. The platform must not infer a diagnosis from them.

The problem becomes more complicated when patients need to travel.

Consider a patient living in a rural area who needs to visit a specialist in a nearby city.

The patient may:

1. Search for a suitable doctor.
2. Find a hospital or clinic.
3. Travel several hours.
4. Spend money on transportation and accommodation.
5. Discover that the doctor is unavailable.
6. Find that the appointment schedule is full.
7. Have to repeat the entire process.

This creates unnecessary financial, logistical, and emotional burdens.

The problem is not necessarily a lack of healthcare professionals. It can also be a lack of accessible, trustworthy, and coordinated information.

SwasthyaPath attempts to address this information and coordination gap.

# 4. Target Users and Stakeholders

## 4.1 Patients

Patients are the primary users of the platform.

They should be able to:

- Create and manage their accounts.
- Maintain basic profile information.
- Search for healthcare professionals.
- Explore medical specialties.
- Search by location and healthcare facility.
- View provider credentials and professional information.
- Check consultation fees.
- View available appointments.
- Book and manage appointments.
- Organise medical documents.
- Receive appointment reminders.
- View upcoming and previous appointments.
- Plan practical aspects of visiting a healthcare facility.

The patient interface should be designed for users with varying levels of technical knowledge.

## 4.2 Healthcare professionals

Doctors and other eligible healthcare professionals should have dedicated accounts.

They should be able to:

- Maintain professional profiles.
- Submit qualifications and registration information for verification.
- Specify specialties and services.
- Associate themselves with hospitals and clinics.
- Manage availability.
- Review appointment requests.
- Accept, reject, or manage bookings according to facility policy.
- Update appointment information.
- Communicate relevant administrative information to patients.

Healthcare professionals must not be able to claim verification without the required verification process.

## 4.3 Hospital and clinic administrators

Facility administrators should be able to:

- Register and manage healthcare facilities.
- Manage facility information.
- Invite or associate healthcare professionals.
- Maintain provider-facility relationships.
- Configure appointment schedules.
- Manage appointment capacity.
- Monitor bookings and cancellations.
- Manage facility-specific administrative information.

Facility administrators should only access the information permitted by their assigned roles.

## 4.4 Platform administrators

Platform administrators will manage the overall platform.

Responsibilities include:

- User and role administration.
- Provider verification workflows.
- Facility verification workflows.
- Account suspension and reinstatement.
- System configuration.
- Audit and operational monitoring.
- Support and complaint management.
- Management of platform-level reference data.

Administrative privileges must be restricted and auditable.

# 5. Scope and Boundaries

## 5.1 Included in the project

The proposed platform includes:

- Patient account management.
- Provider directory.
- Medical specialty directory.
- Healthcare facility directory.
- Provider credential verification workflow.
- Location-based discovery.
- Appointment availability management.
- Appointment booking and cancellation.
- Patient document organisation.
- Notifications and reminders.
- Patient dashboard.
- Doctor dashboard.
- Clinic and hospital administration dashboard.
- Basic journey and travel information.
- Controlled AI-assisted navigation.
- Administrative management tools.

## 5.2 Not included in the initial prototype

The following capabilities should not be treated as initial prototype requirements:

- Autonomous disease diagnosis.
- AI-generated prescriptions.
- Automated treatment recommendations.
- Automated emergency triage.
- AI-based replacement of doctor judgement.
- Clinical monitoring that independently determines patient deterioration.
- Automated treatment decisions.
- Integration with ventilators, ECG devices, or other clinical equipment.
- Automated medical-device control.
- Full electronic health record interoperability.
- Large-scale hospital information system replacement.
- Production-grade telemedicine.
- Insurance claim processing.
- Payment settlement and financial reconciliation.

These capabilities would introduce additional clinical, regulatory, security, and operational requirements.

They must not be casually added to the platform.

## 5.3 Proposed development sequence

The recommended initial sequence is:

1. Build a responsive web application.
2. Establish a mobile-ready REST API.
3. Validate the backend architecture.
4. Test the patient and provider workflows.
5. Obtain feedback from healthcare professionals and potential users.
6. Evaluate a controlled hospital pilot.
7. Consider dedicated Android and iOS applications later.

A responsive web application is the proposed first delivery target, not a permanent restriction on mobile development.

# 6. Functional Requirements

## 6.1 Identity and account management

The platform must support different account categories.

Proposed roles:

- `PATIENT`
- `DOCTOR`
- `CLINIC_ADMIN`
- `HOSPITAL_ADMIN`
- `PLATFORM_ADMIN`

Additional roles may be introduced when justified.

Requirements:

- Account registration.
- Login and logout.
- Password management.
- Email or mobile verification where supported.
- Role-based authorization.
- Account status management.
- Profile management.
- Secure session or token management.

A user must not obtain additional permissions simply by modifying frontend requests.

Authorization must be enforced by the backend.

## 6.2 Patient profile management

Patient profiles should contain only information required for the platform's functions.

Possible fields:

- Patient identifier.
- Full name.
- Date of birth or age where necessary.
- Preferred language.
- Contact information.
- General location.
- Emergency contact, if justified and consented to.
- Communication preferences.

Sensitive medical information must not be collected without a clear purpose.

The prototype should use synthetic patient data.

## 6.3 Medical specialty directory

The system must maintain a structured directory of medical specialties.

Examples include:

- General Medicine.
- Orthopaedics.
- Dermatology.
- Cardiology.
- Neurology.
- Paediatrics.
- Gynaecology.
- Ophthalmology.
- ENT.
- Psychiatry.
- Oncology.
- Gastroenterology.

The directory should support descriptions explaining the general role of each specialty.

The descriptions must be reviewed for medical accuracy.

The specialty directory is intended to educate users and improve navigation. It is not a diagnostic engine.

## 6.4 Healthcare provider directory

Each provider should have a structured profile.

Proposed information:

- Provider identifier.
- Name.
- Professional title.
- Qualifications.
- Verified registration information.
- Specialty and subspecialty.
- Experience information.
- Services offered.
- Associated facilities.
- Consultation fees.
- Consultation languages.
- Location.
- Availability.
- Verification status.
- Profile status.

Provider information must have a defined source and update process.

A profile must clearly distinguish between:

- Information submitted by the provider.
- Information independently verified by the platform.
- Information that has not yet been verified.

## 6.5 Provider verification

Verification is a core trust requirement.

The system should support a workflow:

1. Provider submits professional details.
2. Provider submits required supporting information.
3. Platform administrator or authorised verifier reviews the submission.
4. Verification status is updated.
5. Provider receives the result.
6. Relevant verification history is retained.

Possible verification states:

- `PENDING`
- `UNDER_REVIEW`
- `VERIFIED`
- `REJECTED`
- `SUSPENDED`
- `EXPIRED`

Verification must not be represented as proof of clinical outcomes or a guarantee of treatment quality.

Authoritative registration sources and the appropriate verification procedure must be researched for the relevant professional categories and jurisdiction.

## 6.6 Healthcare facility directory

The platform must support hospitals, clinics, and other eligible healthcare facilities.

Proposed fields:

- Facility identifier.
- Facility name.
- Facility type.
- Address.
- Geographic coordinates, where available.
- Contact information.
- Services.
- Associated providers.
- Operating hours.
- Accessibility information.
- Verification status.

A facility may have multiple healthcare professionals.

A healthcare professional may work at multiple facilities.

The relationship must be represented explicitly in the data model.

## 6.7 Provider discovery

Patients should be able to search for healthcare professionals using relevant criteria.

Search filters may include:

- Specialty.
- Location.
- Facility.
- Consultation fee range.
- Availability.
- Language.
- Services offered.
- Consultation mode, where supported.

Search results should be transparent.

The platform must not present a provider as the best medical choice simply because that provider has:

- More patients.
- More reviews.
- More bookings.
- Higher advertising expenditure.
- Greater platform popularity.

Provider discovery should prioritise relevant, verified information and practical suitability.

Paid placement must never be disguised as an objective clinical recommendation.

## 6.8 Appointment availability

Provider availability must come from an actual scheduling source.

The system should support:

- Weekly schedules.
- Specific available dates.
- Appointment durations.
- Break periods.
- Blocked dates.
- Maximum appointment capacity.
- Temporary unavailability.
- Facility-specific schedules.

An available slot must not be generated by AI or inferred from an outdated profile.

The backend must be responsible for checking availability before confirming an appointment.

## 6.9 Appointment booking

Patients should be able to:

1. Select a provider.
2. Select a healthcare facility where applicable.
3. View available dates.
4. Select an available slot.
5. Review booking information.
6. Submit a booking request.
7. Receive a booking confirmation or appropriate status.

Proposed appointment statuses:

- `PENDING`
- `CONFIRMED`
- `CANCELLED`
- `REJECTED`
- `COMPLETED`
- `NO_SHOW`

The exact workflow may depend on whether the facility uses automatic confirmation or provider approval.

### Booking consistency

The backend must prevent two patients from successfully booking the same exclusive appointment slot.

This requires appropriate database transactions, uniqueness constraints, and concurrency handling.

The frontend must not be trusted to enforce booking exclusivity.

## 6.10 Appointment cancellation and rescheduling

The system should support:

- Patient cancellation.
- Provider cancellation.
- Facility cancellation.
- Rescheduling.
- Cancellation reasons where appropriate.
- Status history.
- Notifications.

Cancellation rules should be configurable according to facility policy.

## 6.11 Patient document organisation

Patients should be able to organise relevant documents.

Possible document categories:

- Laboratory reports.
- Imaging reports.
- Prescriptions.
- Previous consultation documents.
- Discharge summaries.
- Referral documents.
- Other medical records.

The initial prototype may support basic secure document upload and metadata management.

Document access must be restricted.

The system must not assume that uploaded documents are clinically verified or automatically interpret their contents.

## 6.12 Notifications

The platform may support:

- Booking confirmation.
- Booking cancellation.
- Appointment reminders.
- Schedule changes.
- Provider unavailability.
- Follow-up reminders.
- Account verification notifications.

Possible delivery channels:

- In-application notifications.
- Email.
- SMS, if an appropriate service is integrated.

Notification delivery must be recorded where operationally necessary.

The system must avoid exposing sensitive medical information in notification previews.

## 6.13 Journey and travel planning

A major objective is to reduce unnecessary patient travel.

The platform may help patients understand:

- Facility location.
- Directions.
- Approximate travel distance.
- Available transport options.
- Facility contact information.
- Appointment date and time.
- Nearby accommodation information, where available.

The initial prototype may use external map and navigation links.

It must not promise accommodation availability or transportation prices unless these come from a reliable source.

The journey module is for logistical assistance, not medical advice.

## 6.14 Doctor dashboard

The provider dashboard should include:

- Profile management.
- Verification status.
- Facility associations.
- Appointment calendar.
- Appointment requests.
- Availability management.
- Basic appointment history.
- Administrative notifications.

Doctors should not be required to use the patient interface to manage their professional activities.

## 6.15 Hospital and clinic dashboard

Facility administrators should have a separate dashboard.

Proposed functionality:

- Facility profile management.
- Provider association management.
- Schedule configuration.
- Appointment overview.
- Booking management.
- Facility operating information.
- Administrative reporting.

The dashboard should not expose patient information beyond the permissions and operational requirements of the facility.

## 6.16 Platform administration

The administrative interface should support:

- Provider verification.
- Facility verification.
- User management.
- Role management.
- Reference data management.
- Complaints and support.
- Audit review.
- Account status management.

Administrative actions affecting verification, appointments, or access must be logged.

# 7. AI Assistance and Its Boundaries

## 7.1 Purpose

AI may be introduced to make the platform easier to understand and use.

It should help users interact with information, not replace the professional judgement of healthcare workers.

## 7.2 Proposed AI capabilities

Possible capabilities include:

### A. Natural-language navigation

A patient may describe their requirement in ordinary language.

The AI component can help convert the description into structured search criteria.

For example:

A patient writes:

"I am looking for a doctor who treats joint-related problems near my town."

The AI may identify relevant search concepts and suggest exploring orthopaedics or general medicine as appropriate informational categories.

It must not claim to diagnose the patient's condition.

### B. Specialty explanations

The AI may explain:

- What a medical specialty generally handles.
- What types of healthcare professionals work in that specialty.
- What information a patient may need before booking.

Explanations should use reviewed information sources.

### C. Search assistance

The AI may translate a natural-language request into structured filters.

For example:

- Specialty.
- Location.
- Preferred language.
- Availability range.
- Facility type.

The actual search must be performed against verified backend data.

### D. Administrative assistance

The AI may help users understand:

- How to book an appointment.
- How to cancel an appointment.
- What a booking status means.
- How to find a facility.
- How to upload documents.

### E. Language assistance

AI may help explain platform information in supported Indian languages.

Translations of important medical or administrative information should be reviewed where accuracy is critical.

## 7.3 Strict AI restrictions

The AI service must not:

- Diagnose a disease.
- Prescribe medication.
- Recommend treatment.
- Claim that a patient has a particular condition.
- Override a doctor's judgement.
- Create fictional provider profiles.
- Invent appointment availability.
- Invent provider qualifications.
- Modify verified credentials.
- Confirm appointments independently of the booking service.
- Make autonomous emergency-care decisions.
- Present uncertain information as established medical fact.

If a user describes potentially urgent or emergency symptoms, the system should provide carefully reviewed emergency guidance and direct the user to appropriate local emergency services or immediate professional care.

The exact escalation language must be developed and reviewed by qualified medical professionals.

## 7.4 AI architecture

AI should be a separate service connected through controlled APIs.

The Spring Boot backend remains the source of truth.

The AI service may request permitted information from the backend, but it cannot directly modify critical platform records.

The intended interaction is:

1. Patient submits a natural-language request.
2. Frontend sends it to the Spring Boot backend.
3. Backend validates the request and permissions.
4. Backend forwards an appropriately scoped request to the AI service.
5. AI returns structured search assistance or an explanation.
6. Backend validates the result.
7. Backend retrieves actual provider and availability data.
8. Frontend displays grounded results.

AI output must be treated as untrusted input.

The AI service must not receive unnecessary patient information.

## 7.5 AI service technology

A separate Python service may be used for AI-related capabilities because of the available AI and language-processing ecosystem.

This does not change the primary backend architecture.

Google ADK or another orchestration framework may be evaluated later if it provides a genuine benefit.

AI orchestration must not become a dependency of core booking, authentication, or provider verification workflows.

# 8. Proposed Technical Architecture

## 8.1 Architectural approach

SwasthyaPath should initially use a modular monolithic architecture.

The system will have one primary backend application divided into clearly defined business modules.

This is preferable to starting with multiple microservices because:

- The project is at an early stage.
- The initial deployment target is relatively small.
- The team needs to understand and maintain the architecture.
- Transactions across modules will initially be important.
- Deployment and debugging should remain straightforward.
- Independent services can be introduced later when justified.

A modular monolith does not mean writing the entire application in a single package or class.

Each module must have a clear responsibility and controlled dependencies.

## 8.2 High-level system architecture

```text
                  PATIENT WEB APPLICATION
                           |
                  DOCTOR WEB DASHBOARD
                           |
                HOSPITAL ADMIN DASHBOARD
                           |
                           v
                 REACT + TYPESCRIPT
                           |
                      REST API
                           |
                           v
              JAVA + SPRING BOOT BACKEND
                           |
        +------------------+------------------+
        |                  |                  |
        v                  v                  v
    IDENTITY            PATIENT            PROVIDER
        |                  |                  |
        +------------------+------------------+
                           |
        +------------------+------------------+
        |                  |                  |
        v                  v                  v
     CLINIC            DISCOVERY          APPOINTMENT
        |                  |                  |
        +------------------+------------------+
                           |
        +------------------+------------------+
        |                  |                  |
        v                  v                  v
     DOCUMENT          NOTIFICATION          JOURNEY
                           |
                           v
                     POSTGRESQL
                           |
                           v
                   EXTERNAL SERVICES

                 AI SERVICE (SEPARATE)
                           |
                  CONTROLLED REST API
                           |
                           v
                  SPRING BOOT BACKEND
```

## 8.3 Technology stack

| Layer | Proposed technology |
|---|---|
| Primary backend | Java |
| Backend framework | Spring Boot |
| Build system | Maven |
| API style | REST |
| Database | PostgreSQL |
| Persistence | Spring Data JPA / Hibernate |
| Database migrations | Flyway |
| Authentication and authorization | Spring Security |
| API documentation | OpenAPI / Swagger |
| Backend testing | JUnit 5, Mockito |
| Frontend | React |
| Frontend language | TypeScript |
| Frontend tooling | Vite |
| Frontend testing | Vitest and React Testing Library |
| AI service | Separate Python service |
| Version control | Git |
| API communication | JSON over HTTPS |

Exact stable versions must be selected and pinned when the implementation environment is established.

The project should maintain a documented compatibility matrix for Java, Spring Boot, Maven, PostgreSQL, and frontend dependencies.

## 8.4 Backend module structure

The proposed modules are:

### Identity Module

Responsibilities:

- User accounts.
- Authentication.
- Roles.
- Permissions.
- Account status.
- Security-related operations.

### Patient Module

Responsibilities:

- Patient profiles.
- Patient preferences.
- Patient account associations.
- Basic patient-specific information.

### Provider Module

Responsibilities:

- Healthcare professional profiles.
- Qualifications.
- Registration information.
- Specialties.
- Verification status.
- Provider-facility relationships.

### Clinic Module

Responsibilities:

- Hospital information.
- Clinic information.
- Facility locations.
- Facility administration.
- Operating hours.
- Facility-provider associations.

### Discovery Module

Responsibilities:

- Specialty search.
- Provider search.
- Facility search.
- Location filtering.
- Search result construction.

The discovery module should not independently invent provider information.

### Appointment Module

Responsibilities:

- Availability.
- Schedules.
- Appointment slots.
- Booking.
- Cancellation.
- Rescheduling.
- Appointment status history.

This module is particularly important because booking consistency must be guaranteed by the backend.

### Document Module

Responsibilities:

- Document metadata.
- Upload handling.
- Secure file references.
- Access control.
- Document categorisation.

### Notification Module

Responsibilities:

- In-application notifications.
- Email integration.
- SMS integration, if enabled.
- Notification history.

### Journey Module

Responsibilities:

- Facility directions.
- Travel-related information.
- External navigation links.
- Appointment travel planning.

### AI Integration Module

Responsibilities:

- Communication with the external AI service.
- Request validation.
- Response validation.
- Data minimisation.
- AI request logging without unnecessary sensitive information.

## 8.5 Module design rules

Each module should have:

- A clear domain responsibility.
- Its own service layer.
- Its own repository interfaces where applicable.
- Explicit request and response DTOs.
- Validation.
- Appropriate exception handling.
- Unit tests.
- Controlled access to other modules.

Controllers should not contain business logic.

Repositories should not be called directly from frontend-facing controllers.

Entities should not be exposed directly as public API responses.

Cross-module dependencies must be intentional and documented.

# 9. Proposed Backend Project Structure

The exact package structure may evolve, but the following is the recommended initial layout.

```text
SwasthyaPath_V1/
|
+-- backend/
|   |
|   +-- pom.xml
|   |
|   +-- src/
|       |
|       +-- main/
|       |   |
|       |   +-- java/
|       |   |   |
|       |   |   +-- com/
|       |   |       |
|       |   |       +-- swasthyapath/
|       |   |           |
|       |   |           +-- SwasthyaPathApplication.java
|       |   |           |
|       |   |           +-- config/
|       |   |           +-- common/
|       |   |           +-- security/
|       |   |
|       |   +-- resources/
|       |       |
|       |       +-- application.yml
|       |       +-- application-dev.yml
|       |       +-- db/
|       |           |
|       |           +-- migration/
|       |
|       +-- test/
|           |
|           +-- java/
|               |
|               +-- com/
|                   |
|                   +-- swasthyapath/
|
+-- frontend/
|   |
|   +-- src/
|       |
|       +-- app/
|       +-- components/
|       +-- features/
|       |   |
|       |   +-- authentication/
|       |   +-- patient/
|       |   +-- provider/
|       |   +-- discovery/
|       |   +-- appointments/
|       |   +-- clinic/
|       |   +-- documents/
|       |   +-- notifications/
|       |
|       +-- services/
|       +-- hooks/
|       +-- types/
|       +-- routes/
|       +-- layouts/
|       +-- assets/
|
+-- ai-service/
|   |
|   +-- service/
|   +-- tests/
|   +-- configuration/
|
+-- docs/
|   |
|   +-- SwasthyaPath_Project_Specification_V1.md
|   +-- architecture/
|   +-- api/
|   +-- database/
|   +-- security/
|   +-- research/
|
+-- scripts/
|
+-- .gitignore
+-- README.md
+-- LICENSE
```

The backend should use a modular package structure rather than creating a separate deployment for every business module.

A possible internal structure for an individual module is:

```text
provider/
|
+-- controller/
+-- service/
+-- repository/
+-- entity/
+-- dto/
+-- mapper/
+-- validation/
+-- exception/
```

The exact implementation should remain consistent across modules.

# 10. Conceptual Database Design

PostgreSQL will be the primary relational database.

The database must represent the relationships between patients, providers, facilities, schedules, and appointments accurately.

The following entities form the initial conceptual model.

## 10.1 Core entities

### User

Represents an account on the platform.

Possible fields:

- id
- email
- phone
- password_hash
- account_status
- created_at
- updated_at

### Role

Represents an account role.

Possible fields:

- id
- name
- description

### UserRole

Connects users with roles.

This allows the system to support users with multiple permitted roles when required.

### PatientProfile

Represents patient-specific profile information.

Possible fields:

- id
- user_id
- full_name
- date_of_birth
- preferred_language
- general_location

### ProviderProfile

Represents a healthcare professional.

Possible fields:

- id
- user_id
- professional_name
- professional_title
- experience_information
- biography
- verification_status

### Qualification

Stores submitted professional qualifications.

### ProfessionalRegistration

Stores relevant registration information and verification metadata.

Sensitive verification documents must not be exposed through public provider APIs.

### Specialty

Represents a medical specialty or subspecialty.

### ProviderSpecialty

Connects providers with one or more specialties.

### HealthcareFacility

Represents a hospital, clinic, or other facility.

### ProviderFacility

Connects providers with healthcare facilities.

It may also store the provider's role or relationship with that facility.

### FacilityService

Represents services offered by a healthcare facility.

### ProviderAvailability

Represents provider schedules and availability rules.

### AppointmentSlot

Represents a bookable time interval where the chosen scheduling model requires explicit slots.

### Appointment

Represents a patient appointment.

Possible fields:

- id
- patient_id
- provider_id
- facility_id
- slot_id
- appointment_status
- scheduled_start
- scheduled_end
- created_at
- updated_at

### AppointmentStatusHistory

Stores relevant status changes.

### PatientDocument

Stores document metadata and secure file references.

### Notification

Stores notification records.

### AuditLog

Stores important security and administrative events.

## 10.2 Important database relationships

```text
USER
 |
 +------ PATIENT_PROFILE
 |
 +------ PROVIDER_PROFILE
 |
 +------ USER_ROLE ------ ROLE

PROVIDER_PROFILE
 |
 +------ PROVIDER_SPECIALTY ------ SPECIALTY
 |
 +------ PROVIDER_FACILITY ------- HEALTHCARE_FACILITY
 |
 +------ PROVIDER_AVAILABILITY

PATIENT_PROFILE
 |
 +------ APPOINTMENT
              |
              +------ PROVIDER_PROFILE
              |
              +------ HEALTHCARE_FACILITY
              |
              +------ APPOINTMENT_SLOT

PATIENT_PROFILE
 |
 +------ PATIENT_DOCUMENT
 |
 +------ NOTIFICATION
```

This is a conceptual relationship model, not a final SQL schema.

The implementation team must define primary keys, foreign keys, unique constraints, indexes, deletion policies, and transaction boundaries.

## 10.3 Data modelling requirements

The database must support:

- Referential integrity.
- Consistent identifiers.
- Proper timestamps.
- Appropriate time-zone handling.
- Database-level uniqueness where necessary.
- Transactional appointment booking.
- Explicit status values.
- Migration-based schema management.

Medical documents should not be stored as unrestricted public URLs.

The file storage strategy must provide controlled access and suitable retention policies.

# 11. API Design

The backend will expose versioned REST APIs.

Proposed base path:

```text
/api/v1
```

The following routes are examples to guide implementation.

They are not a final API contract.

## 11.1 Authentication

```text
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/logout
POST   /api/v1/auth/refresh
POST   /api/v1/auth/verify
```

## 11.2 Patient

```text
GET    /api/v1/patients/me
PUT    /api/v1/patients/me
GET    /api/v1/patients/me/appointments
GET    /api/v1/patients/me/documents
```

## 11.3 Provider

```text
GET    /api/v1/providers
GET    /api/v1/providers/{providerId}
POST   /api/v1/providers
PUT    /api/v1/providers/me
GET    /api/v1/providers/me/appointments
POST   /api/v1/providers/me/verification
```

## 11.4 Specialty

```text
GET    /api/v1/specialties
GET    /api/v1/specialties/{specialtyId}
```

## 11.5 Healthcare facilities

```text
GET    /api/v1/facilities
GET    /api/v1/facilities/{facilityId}
POST   /api/v1/facilities
PUT    /api/v1/facilities/{facilityId}
```

## 11.6 Availability

```text
GET    /api/v1/providers/{providerId}/availability
POST   /api/v1/providers/me/availability
PUT    /api/v1/providers/me/availability/{availabilityId}
DELETE /api/v1/providers/me/availability/{availabilityId}
```

## 11.7 Appointments

```text
POST   /api/v1/appointments
GET    /api/v1/appointments/{appointmentId}
GET    /api/v1/appointments/me
POST   /api/v1/appointments/{appointmentId}/cancel
POST   /api/v1/appointments/{appointmentId}/reschedule
```

## 11.8 Documents

```text
POST   /api/v1/documents
GET    /api/v1/documents
GET    /api/v1/documents/{documentId}
DELETE /api/v1/documents/{documentId}
```

## 11.9 Notifications

```text
GET    /api/v1/notifications
POST   /api/v1/notifications/{notificationId}/read
```

## 11.10 AI assistance

```text
POST   /api/v1/ai/navigation
POST   /api/v1/ai/explain-specialty
```

AI endpoints must not directly create appointments or modify provider records.

# 12. API Design Standards

All APIs should follow consistent conventions.

Requirements:

- Versioned endpoints.
- Request validation.
- Response DTOs.
- Consistent error formats.
- Appropriate HTTP status codes.
- Pagination for large result sets.
- Filtering and sorting where required.
- Authentication and authorization.
- Request size limits.
- Rate limiting for sensitive endpoints.
- OpenAPI documentation.

A common error response format may contain:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "The request contains invalid information.",
  "path": "/api/v1/example"
}
```

The values above are illustrative.

Error responses must not expose internal stack traces, credentials, sensitive patient information, or database details.

# 13. Frontend Architecture

## 13.1 General approach

The initial frontend will use React and TypeScript.

The frontend should be responsive and support:

- Desktop browsers.
- Tablets.
- Mobile browsers.

The user experience should be designed around distinct user roles.

## 13.2 Patient application

Proposed sections:

1. Home.
2. Find a specialist.
3. Find a hospital or clinic.
4. Provider profile.
5. Appointment availability.
6. Booking.
7. My appointments.
8. My documents.
9. Notifications.
10. Account settings.

The home page should make the primary actions easy to find.

## 13.3 Provider dashboard

Proposed sections:

1. Provider overview.
2. Professional profile.
3. Verification information.
4. Facility associations.
5. Appointment calendar.
6. Availability management.
7. Appointment history.
8. Account settings.

## 13.4 Facility administration dashboard

Proposed sections:

1. Facility overview.
2. Facility profile.
3. Associated providers.
4. Schedule management.
5. Appointment overview.
6. Administrative information.

## 13.5 Platform administration dashboard

Proposed sections:

1. Platform overview.
2. User management.
3. Provider verification.
4. Facility verification.
5. Complaints and support.
6. Audit information.
7. Platform configuration.

## 13.6 Frontend standards

- Use TypeScript types for API contracts.
- Keep API communication inside service modules.
- Avoid putting business logic inside UI components.
- Use reusable components.
- Implement loading, empty, error, and success states.
- Validate forms on both frontend and backend.
- Do not rely on frontend role checks as the only security mechanism.
- Make interfaces keyboard-accessible.
- Provide readable layouts and clear language.
- Avoid unnecessary visual complexity.

# 14. Security, Privacy, and Data Protection

Healthcare-related information requires a high level of care.

Security and privacy must be considered from the beginning, even when building a prototype.

## 14.1 Authentication

The system must support secure authentication.

Requirements:

- Secure password hashing.
- Protected authentication endpoints.
- Appropriate token or session handling.
- Account verification where applicable.
- Secure logout and session invalidation.
- Protection against brute-force attempts.

## 14.2 Authorization

Role-based access control must be implemented on the backend.

Examples:

- Patients may access their own profiles and permitted documents.
- Providers may access their own professional information and authorised appointments.
- Facility administrators may access information for their facilities.
- Platform administrators may perform specifically authorised platform operations.

A user must not access another patient's information by changing an identifier in a URL or API request.

Object-level access checks are required.

## 14.3 Data protection

The system should provide:

- HTTPS for data transmission.
- Encryption at rest where appropriate.
- Secure password storage.
- Restricted document access.
- Secret management outside source control.
- Database access restrictions.
- Backup and recovery procedures.
- Appropriate data retention and deletion processes.
- Consent and notice mechanisms.
- Auditability of sensitive operations.

## 14.4 Logging

Logs must not contain:

- Passwords.
- Authentication tokens.
- Full medical documents.
- Unnecessary personal information.
- Sensitive medical details.

Logs should support troubleshooting without unnecessarily exposing patient information.

## 14.5 Audit logs

Important events should be recorded, including:

- Authentication events.
- Provider verification changes.
- Role changes.
- Sensitive document access where appropriate.
- Appointment status changes.
- Administrative actions.

Audit records should be protected against unauthorised modification.

## 14.6 Prototype data restrictions

The initial prototype must use synthetic patient records and clearly labelled sample provider information.

Sample availability must be labelled as demonstration data.

No real patient records should be uploaded into an unreviewed development environment.

No real hospital should be represented as a participating partner without permission.

## 14.7 Production-readiness requirement

The prototype must not be deployed as a live patient-data platform until the following have been reviewed:

- Security architecture.
- Authentication and authorization.
- Data protection.
- Consent and privacy notices.
- File storage.
- Backup and disaster recovery.
- Operational monitoring.
- Regulatory requirements.
- Hospital responsibilities.
- Incident response.
- Clinical and administrative workflows.

A developer review alone is not a substitute for professional security, legal, and clinical review.

# 15. Indian Healthcare Ecosystem and Regulatory Research

SwasthyaPath is initially intended for the Indian healthcare environment.

The project must research existing national digital-health infrastructure before designing integrations.

## 15.1 Ayushman Bharat Digital Mission

The project should study the Ayushman Bharat Digital Mission (ABDM) and its relevant building blocks.

Areas to investigate include:

- Health Facility Registry (HFR).
- Healthcare Professionals Registry (HPR).
- ABHA ecosystem.
- Health information exchange.
- Consent-based sharing.
- Interoperability requirements.

The objective is to understand how SwasthyaPath could work with the existing ecosystem rather than duplicating capabilities unnecessarily.

Integration should only be implemented after understanding the relevant specifications, onboarding requirements, permissions, and technical standards.

## 15.2 Privacy and data protection

The project must review the applicable Indian data protection framework, including the Digital Personal Data Protection Act and the rules, notifications, and implementation requirements applicable at the time of deployment.

The project team must obtain appropriate legal advice before processing real patient information.

## 15.3 Telemedicine

Teleconsultation is not part of the initial prototype.

If it is introduced later, the team must review applicable telemedicine rules, professional obligations, consent requirements, and operational restrictions.

## 15.4 Medical-device and clinical software boundaries

The initial product is designed as a healthcare navigation and coordination platform.

If future functionality begins analysing clinical data to produce medical recommendations, diagnosis, monitoring decisions, or treatment-related outputs, the team must reassess the regulatory classification and obligations.

The team must not assume that all software used in healthcare has the same regulatory status.

## 15.5 Research requirement

Regulatory and interoperability research must use official and current sources.

The team should maintain a separate research document recording:

- Source.
- Date accessed.
- Relevant requirement.
- Impact on the project.
- Open questions.
- Required professional review.

# 16. External Integrations

External services should be introduced only when necessary.

Possible integrations include:

| Integration | Purpose | Initial priority |
|---|---|---|
| Maps and navigation | Facility location and directions | Medium |
| Email provider | Account and appointment notifications | Medium |
| SMS provider | Appointment reminders | Medium |
| Object storage | Secure document storage | Medium |
| ABDM ecosystem | Health ecosystem interoperability | Research first |
| AI service | Navigation and explanation assistance | Later prototype phase |
| Payment gateway | Consultation payments, if required | Not initial scope |

External integrations must be replaceable.

The core appointment and provider modules must not become tightly coupled to a single third-party provider.

# 17. Non-Functional Requirements

## 17.1 Reliability

The backend should handle invalid input, unavailable services, and database errors gracefully.

Critical booking operations must maintain consistency.

## 17.2 Performance

The initial system should provide responsive search and booking experiences under the expected prototype workload.

Performance targets should be defined after the initial deployment environment and test workload are known.

## 17.3 Scalability

The system should allow future expansion in:

- Users.
- Providers.
- Facilities.
- Appointment volume.
- Geographic coverage.
- Language support.
- External integrations.

The architecture should not introduce distributed-system complexity before there is a measurable need.

## 17.4 Maintainability

The codebase should have:

- Clear package boundaries.
- Consistent naming.
- Small, focused classes.
- Explicit interfaces.
- Documented module responsibilities.
- Automated tests.
- Reproducible builds.
- Database migrations.

## 17.5 Accessibility

The interface should consider:

- Readable typography.
- Sufficient contrast.
- Keyboard navigation.
- Screen-reader compatibility.
- Clear form labels.
- Simple navigation.
- Mobile usability.

## 17.6 Localisation

The platform should be designed to support multiple languages.

English may be used as the initial development language.

Additional Indian languages can be introduced through a structured localisation system rather than hardcoding text into components.

# 18. Testing Strategy

Testing is required throughout development.

A working user interface does not prove that the underlying system is correct.

## 18.1 Backend unit tests

Use JUnit 5 and Mockito.

Test:

- Service logic.
- Validation.
- Status transitions.
- Permission rules.
- Booking rules.
- Error handling.
- Provider verification workflows.

## 18.2 Repository and database tests

Test:

- Entity relationships.
- Repository queries.
- Database constraints.
- Migration execution.
- Transaction behaviour.
- Appointment concurrency.

The test environment should use a database configuration representative of the actual PostgreSQL deployment.

## 18.3 API integration tests

Test:

- Authentication.
- Authorization.
- Request validation.
- Response formats.
- Error responses.
- Resource ownership.
- Pagination and filtering.

## 18.4 Frontend tests

Test:

- Login and registration.
- Navigation.
- Provider search.
- Provider profile display.
- Appointment booking.
- Appointment cancellation.
- Dashboard permissions.
- Loading and error states.

## 18.5 End-to-end tests

The following workflows should be tested:

### Workflow A: Patient discovers a provider

1. Patient logs in.
2. Patient searches for a specialty.
3. Patient filters by location.
4. Patient opens a provider profile.
5. Patient views facility and availability information.

### Workflow B: Patient books an appointment

1. Patient selects a provider.
2. Patient selects a facility.
3. Patient selects a date and time.
4. Backend validates availability.
5. Appointment is created.
6. Patient receives the correct booking status.

### Workflow C: Provider manages appointments

1. Provider logs in.
2. Provider opens the dashboard.
3. Provider views appointments.
4. Provider updates availability.
5. The system reflects the changes correctly.

### Workflow D: Administrator verifies a provider

1. Provider submits verification information.
2. Administrator reviews the submission.
3. Administrator updates verification status.
4. The provider profile reflects the correct status.
5. The action is recorded in the audit log.

## 18.6 Security tests

Test:

- Unauthorised access.
- Cross-patient data access.
- Cross-facility access.
- Role escalation.
- Invalid tokens.
- Insecure document access.
- Excessive request sizes.
- Input validation.
- Sensitive information leakage.

## 18.7 Acceptance criteria

The prototype should not be considered complete merely because the application starts.

At minimum:

- Backend starts successfully.
- Database migrations execute successfully.
- Frontend builds successfully.
- API documentation is accessible.
- Core patient and provider workflows function.
- Appointment booking is transactionally consistent.
- Role-based access is enforced.
- Automated tests pass.
- No known critical security issue remains unreviewed.
- Sample data is clearly distinguished from real data.
- Setup instructions are reproducible.

# 19. Prototype Development Plan

The development process should be divided into controlled phases.

Each phase should produce a working and reviewable result.

## Phase 0 — Project foundation

Objectives:

- Create the repository.
- Establish the folder structure.
- Configure the Java and Spring Boot project.
- Configure Maven.
- Configure React and TypeScript.
- Configure PostgreSQL.
- Configure environment variables.
- Establish basic build and test workflows.
- Write project setup documentation.

Deliverable:

A clean project that builds and starts successfully.

## Phase 1 — Backend foundation

Objectives:

- Implement application configuration.
- Configure database connectivity.
- Configure Flyway.
- Establish common API response and error handling.
- Configure validation.
- Configure logging.
- Establish module boundaries.
- Configure OpenAPI.

Deliverable:

A stable backend foundation with database connectivity and documented APIs.

## Phase 2 — Identity and security

Objectives:

- Implement account entities.
- Implement roles.
- Implement authentication.
- Implement authorization.
- Implement protected routes.
- Add account-management tests.

Deliverable:

A working role-aware authentication system.

## Phase 3 — Provider and facility directory

Objectives:

- Implement provider profiles.
- Implement specialty records.
- Implement facility records.
- Implement provider-facility relationships.
- Implement verification status.
- Implement provider search.
- Add sample provider data.

Deliverable:

A working provider and facility discovery system.

## Phase 4 — Appointment management

Objectives:

- Implement schedules.
- Implement availability.
- Implement appointment booking.
- Implement cancellation.
- Implement rescheduling.
- Implement concurrency protection.
- Add appointment history.

Deliverable:

A working appointment management system.

## Phase 5 — Patient interface

Objectives:

- Build patient dashboard.
- Build specialty discovery.
- Build provider search.
- Build provider profiles.
- Build appointment workflows.
- Build patient appointment history.

Deliverable:

A working patient-facing application.

## Phase 6 — Provider and facility dashboards

Objectives:

- Build provider dashboard.
- Build facility administration.
- Implement availability management.
- Implement appointment administration.
- Implement relevant role restrictions.

Deliverable:

Separate provider and facility interfaces.

## Phase 7 — Documents and notifications

Objectives:

- Implement document metadata.
- Implement controlled document uploads.
- Implement notification records.
- Implement appointment notifications.
- Add access-control tests.

Deliverable:

Basic patient document organisation and notification capabilities.

## Phase 8 — Journey planning and AI assistance

Objectives:

- Add facility directions.
- Add external navigation links.
- Implement a separate AI integration service.
- Add specialty explanation assistance.
- Add natural-language search assistance.
- Validate AI outputs against backend data.
- Add appropriate emergency guidance.

Deliverable:

A controlled assistance layer that does not modify clinical or scheduling truth.

## Phase 9 — Testing and technical review

Objectives:

- Run backend tests.
- Run frontend tests.
- Run integration tests.
- Test security boundaries.
- Review database design.
- Review API contracts.
- Review module dependencies.
- Review documentation.
- Fix identified issues.

Deliverable:

A reviewed prototype ready for demonstration and further development.

## Phase 10 — Controlled evaluation

Objectives:

- Demonstrate the prototype.
- Collect feedback.
- Review user workflows.
- Discuss operational requirements with a potential hospital.
- Evaluate provider data management.
- Identify integration requirements.
- Prepare a pilot-readiness assessment.

Deliverable:

A documented assessment of whether and how a controlled pilot should proceed.

# 20. Hospital Pilot Strategy

The first hospital pilot should be small and carefully controlled.

The project should not attempt to onboard an entire hospital network immediately.

A possible pilot could include:

- One cooperating healthcare facility.
- A limited number of verified providers.
- A small number of specialties.
- A defined patient group.
- A limited appointment workflow.
- A dedicated support and feedback process.

The facility must explicitly agree to participate.

Provider information and appointment schedules must be validated by the facility.

## 20.1 Pilot prerequisites

Before a real-world pilot:

- Obtain facility permission.
- Identify an accountable facility representative.
- Verify participating providers.
- Confirm scheduling responsibilities.
- Define patient consent and privacy processes.
- Complete security review.
- Define data retention.
- Establish support and complaint handling.
- Define incident response.
- Confirm applicable regulatory requirements.

## 20.2 Pilot evaluation metrics

The platform should be evaluated using practical operational measurements.

Possible metrics:

- Time required to find a suitable provider.
- Percentage of searches producing relevant results.
- Search-to-booking conversion.
- Successful booking rate.
- Incorrect availability information.
- Failed bookings.
- Appointment cancellations.
- Missed appointments.
- Patient understanding of provider information.
- User accessibility feedback.
- Provider and facility administrative workload.
- Patient-reported travel inconvenience.

These metrics assess navigation and coordination.

They must not be misrepresented as evidence that the platform improves clinical outcomes without an appropriate study.

# 21. Risks and Mitigation

| Risk | Potential impact | Mitigation |
|---|---|---|
| Incorrect provider information | Loss of patient trust | Verification and update workflows |
| Outdated availability | Failed journeys and bookings | Facility-controlled scheduling |
| Duplicate bookings | Operational disruption | Transactional booking and constraints |
| AI-generated misinformation | Patient confusion or harm | Restricted AI scope and backend validation |
| Data exposure | Privacy harm | Access controls, encryption, audits |
| Incorrect specialty guidance | Misnavigation | Clinically reviewed informational content |
| Low digital literacy | Poor adoption | Simple, accessible interface |
| Incomplete facility cooperation | Inaccurate data | Controlled pilot agreements |
| Regulatory misunderstanding | Deployment risk | Current legal and professional review |
| Excessive initial complexity | Delayed delivery | Modular monolith and phased scope |
| Dependence on external APIs | Service disruption | Integration boundaries and fallbacks |

# 22. Research Requirements Before Pilot

The development team should maintain a research folder.

Recommended research topics:

## Healthcare access

- Healthcare access challenges in rural India.
- Patient navigation and referral pathways.
- Geographic barriers to specialist access.
- Healthcare information asymmetry.
- Digital health literacy.

## Existing platforms

Study relevant services and systems, including:

- Practo.
- Apollo 24/7.
- eSanjeevani.
- ABDM ecosystem.
- Hospital-owned appointment systems.
- Regional healthcare directories.

The objective is to understand existing capabilities, limitations, and opportunities.

Do not assume that an existing platform lacks a feature without checking its current functionality.

## Provider verification

Research:

- Applicable professional registration authorities.
- Relevant professional registers.
- Verification procedures.
- Facility verification.
- Provider data maintenance.

## Technical research

Research:

- Spring Boot modular monolith design.
- Spring Security.
- PostgreSQL transaction handling.
- Appointment concurrency.
- Secure file storage.
- OpenAPI.
- ABDM interoperability.
- Accessible healthcare interfaces.

## AI safety research

Research:

- AI-assisted patient navigation.
- Hallucination prevention.
- Medical information boundaries.
- Multilingual language models.
- Emergency guidance design.
- Human oversight.

Research findings should be stored with their sources and dates.

# 23. Open-Source and Social Impact Direction

SwasthyaPath should be developed with a strong public-benefit orientation.

The project should explore an open-source core and transparent governance model.

Potential benefits include:

- Greater transparency.
- External technical review.
- Community contributions.
- Reusable infrastructure.
- Easier collaboration.
- Reduced duplication of effort.

However, open-source software does not automatically provide free operation.

Hosting, security, maintenance, provider verification, customer support, and compliance require resources.

The long-term funding model should be investigated without compromising patient welfare.

The project should avoid monetisation models that allow healthcare professionals to purchase misleading rankings or preferential clinical visibility.

Patient access should remain affordable and should not be made dependent on unnecessary paid features.

# 24. Git and Developer Handover

The repository must be organised so that other developers can understand and continue the project.

## 24.1 Repository requirements

The repository should contain:

- Source code.
- README.
- Project specification.
- Architecture documentation.
- API documentation.
- Database documentation.
- Environment configuration examples.
- Test instructions.
- Development setup instructions.
- Licence information, once decided.

## 24.2 Git standards

Use meaningful commits.

Examples:

```text
chore: initialize project structure
feat: add identity module
feat: implement provider directory
feat: add facility management
feat: implement appointment booking
test: add appointment concurrency tests
docs: add API documentation
fix: prevent duplicate appointment bookings
```

Avoid committing:

- Passwords.
- API keys.
- Access tokens.
- Production database credentials.
- Real patient documents.
- Private verification documents.
- Unnecessary generated files.

## 24.3 Handover documentation

The development handover should include:

1. Project overview.
2. Architecture explanation.
3. Technology stack.
4. Setup instructions.
5. Environment configuration.
6. Database schema.
7. API documentation.
8. Module responsibilities.
9. Known bugs.
10. Known limitations.
11. Test results.
12. Future development tasks.

The generated prototype should be reviewed by developers before further development.

Every developer should understand the responsibilities and limitations of the modules they modify.

# 25. Development Rules for AI-Assisted Coding

AI-assisted development tools may be used to accelerate implementation.

However, generated code must follow the project architecture and must be reviewed.

The following rules apply:

1. Do not generate the entire application in one uncontrolled step.
2. Follow the defined development phases.
3. Read the project specification before modifying code.
4. Preserve established module boundaries.
5. Do not introduce additional frameworks without justification.
6. Do not duplicate business logic across modules.
7. Do not expose database entities directly through public APIs.
8. Do not bypass backend validation.
9. Do not use mock data in production-facing workflows without clear labelling.
10. Do not fabricate provider credentials or availability.
11. Write tests alongside important business functionality.
12. Run the relevant tests after modifications.
13. Review security-sensitive code manually.
14. Document architectural decisions.
15. Do not silently rewrite unrelated working modules.
16. Report known limitations rather than hiding them.

The AI coding tool should work in controlled tasks and produce understandable code.

A generated implementation is a starting point for review, not proof of correctness.

# 26. Initial Definition of Done

The first prototype will be considered demonstrable when:

- The project builds from a clean checkout.
- The backend starts successfully.
- PostgreSQL connectivity works.
- Database migrations execute correctly.
- Authentication works.
- Role-based access is enforced.
- Sample providers and facilities can be displayed.
- Provider search works.
- Provider verification status is visible.
- Availability can be managed.
- Patients can book and cancel appointments.
- Duplicate booking attempts are handled correctly.
- Patient and provider dashboards are functional.
- Core API documentation exists.
- Automated tests cover important workflows.
- Sample data is clearly identified.
- Setup and handover documentation is complete.

The prototype is not production-ready merely because these conditions are met.

A separate readiness review is required before any real patient-data deployment.

# 27. Future Roadmap

Possible future developments include:

- Dedicated Android application.
- Dedicated iOS application.
- Additional Indian language support.
- ABDM integration.
- Secure health-record interoperability.
- Expanded facility integrations.
- Verified referral workflows.
- Teleconsultation, subject to professional and regulatory requirements.
- Improved travel and accommodation coordination.
- More advanced administrative analytics.
- Better accessibility support.
- Additional AI-assisted navigation capabilities.

Any future clinical functionality must undergo a separate safety, regulatory, and clinical review.

# 28. Initial Assumptions and Open Questions

The following points remain to be confirmed.

1. Which city or geographical region should be considered for the first evaluation?
2. Which hospital or clinic might participate in the pilot?
3. Will the first provider records be entered manually or imported from an existing facility system?
4. Who will be responsible for verifying provider credentials?
5. Does the facility already have an appointment scheduling system?
6. Will the first prototype use manual appointment confirmation or automatic confirmation?
7. Which patient-facing languages should be prioritised?
8. Will document upload be included in the first demonstration?
9. Will travel planning initially use external navigation services?
10. Is teleconsultation a long-term requirement or outside the current project vision?
11. What are the expectations of the other developers who will receive the repository?
12. What open-source licence and project governance model should be adopted?

These questions should be answered through discussion and research rather than arbitrary technical assumptions.

# 29. Final Project Direction

SwasthyaPath is intended to address a practical problem in healthcare access: patients often struggle to navigate the services that are already available to them.

The platform should help bridge the gap between patients, qualified healthcare professionals, and healthcare facilities.

Its success should not be measured by the number of AI features, the complexity of its technology stack, or the number of users alone.

It should be measured by whether it makes healthcare information more accessible, provider discovery more trustworthy, appointment coordination more reliable, and the overall process less burdensome for patients.

The project will begin with a carefully scoped prototype built on a maintainable Java and Spring Boot backend, a React and TypeScript frontend, and PostgreSQL.

It will use AI only as a supporting technology.

The first objective is to establish a reliable, understandable, and testable foundation. Further development should be guided by technical review, medical-professional input, patient feedback, and the practical requirements of a cooperating healthcare facility.

**SwasthyaPath should make navigating healthcare easier while keeping healthcare decisions where they belong: with patients and qualified medical professionals.**

---

**End of Preliminary Project Specification — Version 1.0**