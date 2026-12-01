# Build Report 03: Identity, Authentication, and Authorization

- **Document:** `03_IDENTITY_AND_SECURITY.md`
- **Project:** SwasthyaPath_V1
- **Specification Reference:** `docs/SwasthyaPath_Project_Specification_V1.md` (Version 1.0)
- **Phase:** Phase 2 — Identity and Security
- **Date:** 2026-11-30
- **Status:** Complete / Verified

---

## 1. Authentication & Security Architecture

The Identity and Access Management (IAM) subsystem uses a stateless **JWT Access Token + Database-Persisted Refresh Token** strategy integrated with Spring Security 6:

- **Access Tokens (`JwtTokenProvider`):**
  - Signed using HMAC-SHA256 (`io.jsonwebtoken:jjwt` v0.12.6) with a configurable 256-bit+ secret (`JWT_SECRET`).
  - Short-lived (default: `900` seconds / 15 minutes), carrying `sub` (User UUID), `email`, and `roles` claims.
  - Validated per request by `JwtAuthenticationFilter`.
- **Refresh Tokens (`RefreshToken` entity & `RefreshTokenRepository`):**
  - Cryptographically random 48-byte URL-safe opaque tokens (`SecureRandom`).
  - Stored in the `refresh_tokens` table solely as **SHA-256 hex digests** (`token_hash`) so raw tokens are never persisted at rest.
  - Default TTL: `604800` seconds (7 days).
  - Supports **token rotation** on `/api/v1/auth/refresh` (the previous refresh token is revoked immediately when a new pair is issued).
  - Server-side revocation on `/api/v1/auth/logout` or upon account suspension/deactivation.
- **Password Security:**
  - Hashed with `BCryptPasswordEncoder` (`password_hash` column); plaintext passwords are never stored or logged.
- **Live Account Status Enforcement:**
  - On every authenticated request, `JwtAuthenticationFilter` loads `UserPrincipal` and verifies `isEnabled()` and `isAccountNonLocked()`, blocking `SUSPENDED` or `DEACTIVATED` accounts even if they hold an unexpired access token.
- **Frontend Token Storage Guidance:**
  - Frontend clients must never persist access or refresh tokens in `localStorage` or `sessionStorage` where XSS could extract them. Access tokens should be held in memory, and production web deployments should pair refresh workflows with `HttpOnly`, `Secure`, `SameSite=Lax/Strict` cookies.

---

## 2. Roles and Permissions

Five initial platform roles are seeded via Flyway migration `V2__identity_schema.sql`:

| Role | Scope & Permissions | Self-Registration Allowed? |
|---|---|---|
| `PATIENT` | Default role; discovery, profile management, own appointments/documents, `/api/v1/auth/me`, `/api/v1/users/{ownId}` | Yes (Default) |
| `DOCTOR` | Healthcare professional account; profile & availability management (subsequent phases) | Yes |
| `CLINIC_ADMIN` | Clinic facility administration (subsequent phases) | **No** (Blocked with `403 FORBIDDEN`) |
| `HOSPITAL_ADMIN` | Hospital facility administration (subsequent phases) | **No** (Blocked with `403 FORBIDDEN`) |
| `PLATFORM_ADMIN` | Full user/role/status administration (`/api/v1/admin/users/**`), verification & audit oversight | **No** (Blocked with `403 FORBIDDEN`) |

### Privilege Escalation Prevention
- Public `POST /api/v1/auth/register` inspects `requestedRole`. Any attempt to register with `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, or `PLATFORM_ADMIN` is rejected with `403 FORBIDDEN` and recorded in `audit_logs` as `PRIVILEGE_ESCALATION_ATTEMPT`.
- Role assignment (`PUT /api/v1/admin/users/{userId}/roles`) and status updates (`PATCH /api/v1/admin/users/{userId}/status`) are strictly gated behind `@PreAuthorize("hasRole('PLATFORM_ADMIN')")`.
- Object-level authorization on `GET /api/v1/users/{userId}` is enforced via `@PreAuthorize("hasRole('PLATFORM_ADMIN') or #userId == principal.id")`.

---

## 3. Database Schema (`V2__identity_schema.sql`)

Created and validated via Flyway:
- `users`: `id` (UUID PK), `email` (unique), `phone` (unique, nullable), `full_name`, `password_hash`, `account_status` (`ACTIVE`, `PENDING_VERIFICATION`, `SUSPENDED`, `DEACTIVATED`), `created_at`, `updated_at`.
- `roles`: `id` (UUID PK), `name` (unique), `description`.
- `user_roles`: Composite PK `(user_id, role_id)` with cascading foreign keys.
- `refresh_tokens`: `id` (UUID PK), `user_id` (FK), `token_hash` (unique), `expires_at`, `revoked`, `created_at`.

---

## 4. Implemented Endpoints

### Public Authentication Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Register a new `PATIENT` or `DOCTOR` account; returns `201 Created` with tokens and user summary |
| `POST` | `/api/v1/auth/login` | Authenticate via email/password; returns `200 OK` with JWT access & refresh tokens |
| `POST` | `/api/v1/auth/refresh` | Rotate refresh token and issue a fresh access token |

### Authenticated User Endpoints
| Method | Endpoint | Access Control | Description |
|---|---|---|---|
| `POST` | `/api/v1/auth/logout` | Authenticated | Revokes supplied refresh token or all user refresh tokens |
| `GET` | `/api/v1/auth/me` | Authenticated | Returns current authenticated user's profile and roles |
| `GET` | `/api/v1/users/me` | Authenticated | Alias for current user profile |
| `GET` | `/api/v1/users/{userId}` | `PLATFORM_ADMIN` or owner (`#userId == principal.id`) | Object-level protected user lookup |

### Platform Administration Endpoints (`PLATFORM_ADMIN` Only)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/admin/users` | Paginated list of registered user accounts |
| `GET` | `/api/v1/admin/users/{userId}` | Inspect user account details |
| `PATCH` | `/api/v1/admin/users/{userId}/status` | Update `accountStatus` (`ACTIVE`, `PENDING_VERIFICATION`, `SUSPENDED`, `DEACTIVATED`); automatically revokes refresh tokens on suspension/deactivation |
| `PUT` | `/api/v1/admin/users/{userId}/roles` | Assign/update roles for a user account |

---

## 5. Verification & Test Results

Executed `mvn -f backend/pom.xml clean test`:
- **Status:** `[INFO] BUILD SUCCESS`
- **Total Tests:** `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`
- **Identity & Security Integration Tests (`IdentitySecurityIntegrationTests` — 6 tests):**
  1. `registerPatientSuccessfullyAndHashesPassword`: Verifies `201 Created`, default `PATIENT` role, and BCrypt password hashing (`$2...`).
  2. `registerPrivilegeEscalationAttemptIsBlocked`: Verifies `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, and `PLATFORM_ADMIN` self-registration attempts return `403 FORBIDDEN`.
  3. `loginWithValidAndInvalidCredentials`: Verifies `DOCTOR` login succeeds (`200 OK`) and invalid password / unknown email return `401 UNAUTHORIZED`.
  4. `currentUserAndObjectLevelAuthorizationAreEnforced`: Verifies unauthenticated `/auth/me` returns `401`, authenticated `/auth/me` succeeds, owner access to `/users/{ownId}` succeeds, cross-user access `/users/{otherId}` returns `403 FORBIDDEN`, and non-admin access to `/admin/users` returns `403 FORBIDDEN`.
  5. `platformAdminCanManageRolesAndSuspendAccounts`: Verifies `PLATFORM_ADMIN` can list users, assign `CLINIC_ADMIN`, suspend an account, and that suspended users are immediately blocked on both existing JWTs (`401`) and new login attempts (`403`).
  6. `refreshTokenRotationAndLogoutInvalidationWork`: Verifies refresh token rotation, rejection of reused rotated tokens (`401`), and invalidation upon logout.

---

## 6. Known Security Limitations

1. **Rate Limiting / Brute-Force Protection:** Endpoint-level rate limiting (e.g., Bucket4j or reverse-proxy throttling on `/api/v1/auth/login` and `/register`) is not yet implemented and should be added before public exposure.
2. **Email / Mobile Verification:** Email and SMS OTP verification workflows are deferred until notification provider integrations are introduced in Phase 7.
3. **Bootstrap Admin Provisioning:** Initial `PLATFORM_ADMIN` accounts cannot be created via public API and must be provisioned via secure database seed or administrative CLI script in deployment environments.
4. **Development JWT Secret Fallback:** `application.yml` defines a development-only fallback for `jwt.secret`; production deployments must supply a cryptographically random `JWT_SECRET` via environment variables.
