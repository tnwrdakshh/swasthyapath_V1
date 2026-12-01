# Build Report 06: Patient Web Application

## 1. Overview
This report documents the implementation of Phase 06 for **SwasthyaPath_V1**, delivering the patient-facing React 19 and TypeScript web application connected directly to the Spring Boot REST API (`/api/v1`).

---

## 2. Implemented Pages and Routes

| Route | Page Component | Access | Purpose |
|---|---|---|---|
| `/` | `HomePage` | Public | Calm healthcare landing page explaining verified credentials, live availability, and neutral discovery. |
| `/register` | `RegisterPage` | Public | Patient registration with client-side validation and `PATIENT` role assignment. |
| `/login` | `LoginPage` | Public | Authentication with redirect back to the intended protected route. |
| `/specialties` | `SpecialtyDirectoryPage` | Public | Searchable clinical specialty catalog linked to provider discovery. |
| `/providers` | `ProviderSearchPage` | Public | Multi-filter provider discovery (keyword, specialty, city, verification status) with neutral ordering. |
| `/providers/:providerId` | `ProviderProfilePage` | Public | Provider credentials, verification badge, qualifications, medical council registration, and facility affiliations. |
| `/facilities/:facilityId` | `FacilityInformationPage` | Public | Facility type, address, contact details, operating hours, accessibility info, and verification badge. |
| `/booking/:providerId` | `AppointmentBookingPage` | Public view / Auth to book | Live availability slot lookup by facility and date, plus appointment booking submission. |
| `/dashboard` | `PatientDashboardPage` | Protected | Patient overview with quick actions and upcoming consultations. |
| `/appointments` | `MyAppointmentsPage` | Protected | Full appointment history, status badges, and cancellation workflow with reason capture. |
| `/settings` | `AccountSettingsPage` | Protected | Authenticated user profile, role, and account status view. |

---

## 3. Reusable Components & Architecture
- **API Client (`src/api/apiClient.ts`)**: Centralized `fetch` wrapper injecting `Authorization: Bearer <token>`, parsing unified `ApiResponse<T>` and `ApiErrorResponse` payloads into typed `ApiError` instances.
- **Type Definitions (`src/types/api.ts`)**: Complete TypeScript interfaces matching backend DTOs (`AuthResponse`, `Specialty`, `ProviderProfile`, `ProviderSearchResult`, `HealthcareFacility`, `AppointmentSlot`, `Appointment`, `Page<T>`).
- **Auth State (`src/context/AuthContext.tsx`) & `ProtectedRoute.tsx`**: Manages JWT session hydration via `GET /users/me`, login, registration, logout, and route protection.
- **Shared UI Components**:
  - `VerificationPill.tsx`: Distinct visual indicator for `VERIFIED` vs. `PENDING`/unverified status.
  - `AppointmentStatusBadge.tsx`: Distinct status badges for `CONFIRMED`, `PENDING`, `CANCELLED`, `REJECTED`, `COMPLETED`, `NO_SHOW`.
  - `AlertBanner.tsx`: Dismissible contextual alert banner for info, success, warning, and API error states.
  - `Header.tsx` & `MainLayout.tsx`: Responsive navigation bar with `V1 Prototype` badge and role-aware links.

---

## 4. Verification & Build Results
1. **Frontend TypeScript & Production Build**:
   - Command: `npm --prefix frontend run build` (`tsc -b && vite build`)
   - Result: **Passed** (49 modules transformed, 0 TypeScript or bundling errors).
2. **Frontend Linter**:
   - Command: `npm --prefix frontend run lint` (`oxlint`)
   - Result: **Passed with 0 errors** (4 non-blocking warnings across 30 files).
3. **Backend API Integration Suite**:
   - Command: `mvn -f backend/pom.xml test`
   - Result: **19 tests run, 0 failures, 0 errors, 0 skipped** (confirming all `/auth/*`, `/specialties`, `/facilities`, `/providers`, `/discovery/providers`, `/availability/slots`, and `/appointments/*` endpoints consumed by the frontend).

---

## 5. Known Limitations
- **Token Storage**: The prototype currently stores the JWT access token in `localStorage` (`sp_access_token`); migrating to `HttpOnly` cookie-based refresh/session handling is recommended before production deployment.
- **Frontend Automated Test Suite**: No standalone Vitest/Playwright runner is configured in `frontend/package.json` yet; UI verification relied on TypeScript strict compilation (`verbatimModuleSyntax`), `oxlint`, and backend integration tests.
- **Provider/Facility Dashboards & Rescheduling UI**: Provider schedule management, facility admin UI, and patient rescheduling UI are scheduled for subsequent phases.
