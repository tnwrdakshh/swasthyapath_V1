# SwasthyaPath_V1 Security Documentation

> **Important Note:** This document summarizes implemented security controls and known prototype limitations. A formal third-party penetration test or regulatory compliance audit has **not** been conducted.

## 1. Authentication & Token Architecture
- **Stateless JWT Access Tokens**: Signed with HMAC-SHA (`JJWT 0.12.6`), short-lived (default 900s / 15m).
- **Rotating Refresh Tokens**: Cryptographically random tokens hashed in PostgreSQL (`refresh_tokens`), rotated on refresh, and revocable on logout.
- **Password Hashing**: `BCryptPasswordEncoder` (no plaintext passwords stored or logged).

## 2. Authorization & Access Control
- **Role-Based Access Control (RBAC)**: `PATIENT`, `DOCTOR`, `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, `PLATFORM_ADMIN`.
- **Privilege Escalation Prevention**: Self-registration rejects `CLINIC_ADMIN`, `HOSPITAL_ADMIN`, and `PLATFORM_ADMIN` (`403 Forbidden`) and logs `PRIVILEGE_ESCALATION_ATTEMPT` to `audit_logs`.
- **Verification Protection**: Only `PLATFORM_ADMIN` can update verification status for providers and facilities.
- **Object-Level Authorization**:
  - Patients can access/cancel/reschedule only their own appointments and download/delete only their own documents.
  - Facility admins (`CLINIC_ADMIN` / `HOSPITAL_ADMIN`) are restricted to facilities they created (`createdByUserId`).
  - Providers can manage only appointments belonging to their `ProviderProfile`.

## 3. Known Security Limitations (Prototype)
1. **Frontend JWT Storage**: `localStorage` (`sp_access_token`) is used in the prototype; `HttpOnly` cookie storage is recommended before production.
2. **Default Dev Secrets**: `application.yml` contains fallback development `JWT_SECRET` and `application-dev.yml` dev settings; production deployments must inject strong secrets via environment variables.
3. **No Rate Limiting**: Public endpoints (`/auth/login`, `/auth/register`, `/ai/*`) do not yet enforce API rate limiting.
4. **Local Document Storage**: `LocalDocumentStorageAdapter` stores unencrypted `.bin` files on local disk; production requires encrypted object storage (e.g., S3/GCS with KMS).
5. **DPDP Act Compliance**: Legal and clinical compliance reviews are required before handling real patient data.
