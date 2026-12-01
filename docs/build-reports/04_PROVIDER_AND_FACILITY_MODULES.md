# Build Report 04: Provider, Specialty, Facility, and Discovery Modules

## 1. Overview
This report documents the implementation of Phase 04 for **SwasthyaPath_V1**, delivering:
- Medical specialties catalog and seeding.
- Healthcare facility profiles and admin verification.
- Provider profile management with qualifications, registration, and facility associations.
- Administrative verification workflow (`PENDING`, `UNDER_REVIEW`, `VERIFIED`, `REJECTED`, `SUSPENDED`, `EXPIRED`).
- Non-sponsored discovery search and filtering.

---

## 2. Implemented Schema (Flyway Migration V3)
Location: `backend/src/main/resources/db/migration/V3__provider_facility_schema.sql`

1. **`specialties`**: Stores standardized clinical specialties with predefined sample seeds (`Cardiology`, `Neurology`, `Pediatrics`, `Orthopedics`, `Dermatology`, `Oncology`, `General Medicine`, `Gastroenterology`, `Pulmonology`, `Endocrinology`, `Nephrology`, `Psychiatry`).
2. **`facilities`**: Hospitals and clinics (`name`, `facility_type`, `address_line`, `city`, `state`, `postal_code`, coordinates, contact, operating hours, `verification_status`).
3. **`provider_profiles`**: Doctor profiles tied 1:1 to users with `professional_name`, `professional_title`, `years_of_experience`, `biography`, `languages_spoken`, `verification_status`, and audit fields (`verified_at`, `verified_by_user_id`).
4. **`provider_qualifications`**: Academic degrees and institutions.
5. **`provider_registrations`**: Medical council registration details.
6. **`provider_specialties`**: Many-to-many relationship linking providers to recognized specialties.
7. **`provider_facilities`**: Provider affiliations with facilities including relationship type, consultation fee, currency, and active status.

---

## 3. Implemented Modules and Endpoints

### 3.1 Specialty Catalog (`com.swasthyapath.provider`)
- `GET /api/v1/specialties` — List all active medical specialties (public).
- `GET /api/v1/specialties/{id}` — Retrieve specialty by UUID (public).
- `GET /api/v1/specialties/slug/{slug}` — Retrieve specialty by slug (public).

### 3.2 Healthcare Facilities (`com.swasthyapath.clinic`)
- `POST /api/v1/facilities` — Register a facility (requires `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, or `PLATFORM_ADMIN`).
- `GET /api/v1/facilities/{id}` — Retrieve facility details (public).
- `PATCH /api/v1/facilities/{id}/verification` — Update facility verification status (requires `PLATFORM_ADMIN`).

### 3.3 Provider Profiles (`com.swasthyapath.provider`)
- `POST /api/v1/providers/me` — Create doctor provider profile (requires `DOCTOR`). Default status is `PENDING`.
- `PUT /api/v1/providers/me` — Update doctor provider profile (requires `DOCTOR`).
- `GET /api/v1/providers/me` — Retrieve logged-in doctor profile (requires `DOCTOR`).
- `GET /api/v1/providers/{id}` — Retrieve public provider profile (public).
- `PATCH /api/v1/providers/{id}/verification` — Administrative decision on verification status (requires `PLATFORM_ADMIN`).

### 3.4 Discovery Service (`com.swasthyapath.discovery`)
- `GET /api/v1/discovery/providers` — Non-sponsored provider discovery (public).
  - Filters supported: `query` (name/bio text), `specialtyId`, `specialtySlug`, `city`, `state`, `facilityId`, `verificationStatus`, `minExperience`.
  - Neutral deterministic sorting: ordered by creation date, no sponsored rank or paid boost.

---

## 4. Security and Governance Controls
1. **Verification Protection**:
   - Provider details default to `PENDING` on creation.
   - Self-verification is strictly forbidden; non-admin users attempting verification encounter `403 Forbidden`.
   - Facility verification restricted to `PLATFORM_ADMIN`.
2. **Access Control**:
   - Only doctors (`DOCTOR` role) can author doctor profiles.
   - Public GET routes allowed for directory, specialty, and provider discovery.

---

## 5. Automated Tests and Verification
- Suite: `ProviderFacilityIntegrationTests.java` + existing `IdentitySecurityIntegrationTests.java` and `SwasthyaPathArchitectureTests.java`.
- Results: **16 tests run, 0 failures, 0 errors, 0 skipped**.
  - `testSpecialtiesListingAndRetrieval`: Confirms Flyway seeded specialties can be listed and retrieved by slug.
  - `testFacilityLifecycleAndPermissions`: Confirms RBAC restrictions on facility creation and verification workflow.
  - `testProviderProfileAndVerificationLifecycle`: Tests provider profile creation, specialty and facility association, privilege escalation denial, platform admin verification, and multi-criteria discovery search.
  - `testInvalidProviderProfileRequest`: Confirms field validations trigger standard `400 Bad Request` with structured error details.

---

## 6. Known Limitations and Remaining Work
- Geolocation distance ranking (e.g. PostGIS radius calculations) is deferred to future spatial indexing enhancements.
- Appointment scheduling, slots, and patient booking flows are deferred to Phase 05.
