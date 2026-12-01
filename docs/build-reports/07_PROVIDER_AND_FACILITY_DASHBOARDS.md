# Build Report 07: Provider and Facility Administration Dashboards

## 1. Overview
This report documents the implementation of Phase 07 for **SwasthyaPath_V1**, delivering the role-restricted **Healthcare Provider Portal** (`DOCTOR`) and **Facility Administration Portal** (`CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`), along with backend facility-scoped authorization and administrative endpoints.

---

## 2. Pages & Components Implemented

### 2.1 Provider Dashboard (`frontend/src/pages/ProviderDashboardPage.tsx`, route `/provider/dashboard`)
Restricted via `ProtectedRoute` (`allowedRoles={['DOCTOR']}`):
- **Overview Tab**: Displays read-only verification status (`VerificationPill`), associated facility count, confirmed upcoming appointments, pending requests, and affiliated facility cards.
- **Profile & Qualifications Tab**: Create (`POST /api/v1/providers/me`) or update (`PUT /api/v1/providers/me`) professional name, title, experience, bio, languages, clinical specialties, medical council registration, and academic qualifications. Verification status and admin notes are strictly read-only.
- **Availability & Schedules Tab**: Create and view recurring weekly schedules (`POST /api/v1/availability/schedules`), add specific date availability overrides (`POST /api/v1/availability/dates`), and record/view blocked dates (`POST /api/v1/availability/blocked-dates`).
- **Appointments Tab**: Filterable view (`ALL`, `PENDING`, `CONFIRMED`, `HISTORY`) with explicit, note-backed status transitions (`CONFIRMED`, `COMPLETED`, `NO_SHOW`, `CANCELLED` via `PATCH /api/v1/appointments/{id}/status`).

### 2.2 Facility Administration Dashboard (`frontend/src/pages/FacilityDashboardPage.tsx`, route `/facility/dashboard`)
Restricted via `ProtectedRoute` (`allowedRoles={['CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN']}`):
- **Facility Selector & Registration**: Lists only permitted facilities (`GET /api/v1/facilities/me`) and allows registering a new facility (`POST /api/v1/facilities`, defaulting to `PENDING`).
- **Overview Tab**: Displays read-only verification status, associated provider count, active schedule count, facility appointments count, and address/operating hours summary.
- **Facility Profile & Hours Tab**: Edit facility details, operating hours, contact info, and accessibility info (`PUT /api/v1/facilities/{id}`).
- **Associated Providers Tab**: View associated providers (`GET /api/v1/facilities/{id}/providers`), associate providers with relationship type and consultation fee (`POST /api/v1/facilities/{id}/providers`), and remove associations (`DELETE /api/v1/facilities/{id}/providers/{providerId}`).
- **Schedule Administration Tab**: View facility schedules (`GET /api/v1/availability/schedules/facilities/{id}`) and assign weekly schedules for associated providers (`POST /api/v1/availability/schedules/facilities/{id}/providers/{providerId}`).
- **Appointments Tab**: View facility-scoped appointments (`GET /api/v1/appointments/facility/{id}`) with explicit status actions (`COMPLETED`, `CANCELLED`).

### 2.3 Navigation & Route Protection Updates
- `frontend/src/routes/ProtectedRoute.tsx`: Extended with `allowedRoles?: RoleName[]` to render an explicit `Access Denied` alert when an authenticated user lacks the required role.
- `frontend/src/components/layout/Header.tsx` & `LoginPage.tsx`: Role-aware navigation links (`Provider Portal`, `Facility Portal`) and post-login role routing.

---

## 3. Backend Authorization & API Additions
1. **Facility-Scoped Admin Authorization**:
   - `FacilityController` & `FacilityService`: Added `GET /api/v1/facilities/me`, `GET /api/v1/facilities/{facilityId}/providers`, `POST /api/v1/facilities/{facilityId}/providers`, and `DELETE /api/v1/facilities/{facilityId}/providers/{providerId}`. All mutations enforce `facility.createdByUserId == actor.id` (unless `PLATFORM_ADMIN`) and record events via `AuditService`.
   - `SecurityConfig`: Secured `GET /api/v1/facilities/me` as `.authenticated()` before the public `GET /api/v1/facilities/**` rule.
   - `AppointmentService` & `AppointmentController`: Restricted `CLINIC_ADMIN`/`HOSPITAL_ADMIN` appointment access (`checkManagePermission`, `checkStatusUpdatePermission`, `checkViewPermission`) to facilities they created, and added `GET /api/v1/appointments/facility/{facilityId}`.
   - `AvailabilityService` & `AvailabilityController`: Added `GET /api/v1/availability/schedules/facilities/{facilityId}` and `POST /api/v1/availability/schedules/facilities/{facilityId}/providers/{providerId}` with facility ownership validation.

---

## 4. Verification & Test Results
1. **Backend Integration Tests**:
   - Command: `mvn -f backend/pom.xml test`
   - Result: **20 tests run, 0 failures, 0 errors, 0 skipped**.
   - Includes new `FacilityAdminAuthorizationIntegrationTests` verifying `/facilities/me` isolation, facility provider association/removal, facility schedule creation, facility appointment access, and `403 Forbidden` enforcement across non-owning facility admins.
2. **Frontend Build & Lint**:
   - Command: `npm --prefix frontend run build` (`tsc -b && vite build`) -> **Passed** (51 modules transformed, 0 errors).
   - Command: `npm --prefix frontend run lint` (`oxlint`) -> **Passed with 0 errors** (9 warnings across 32 files).

---

## 5. Known Limitations
- **Facility Admin Assignment**: Currently facility admin ownership is determined by `facility.createdByUserId` (with `PLATFORM_ADMIN` override); multi-admin delegation per facility is deferred to future RBAC enhancements.
- **Calendar Visualization**: Appointments in the Provider and Facility portals are displayed as filterable chronological lists rather than a drag-and-drop grid calendar.
