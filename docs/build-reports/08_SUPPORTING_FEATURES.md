# Build Report 08: Supporting Platform Features (Documents, Notifications, Journey Planning)

## 1. Overview
This report documents the implementation of Phase 08 for **SwasthyaPath_V1**, delivering the three supporting backend modules:
- **Patient Documents (`com.swasthyapath.document`)**: Controlled metadata, categorized uploads, opaque storage references, authenticated download, owner-restricted access, and retention-policy deletion.
- **Notifications (`com.swasthyapath.notification`)**: In-application notification persistence, read/unread state management, appointment lifecycle hooks, and pluggable external Email/SMS channel interfaces.
- **Journey Planning (`com.swasthyapath.journey`)**: Facility location & address aggregation, deterministic external navigation links (Google Maps & OpenStreetMap), and appointment-scoped journey details without fabricated travel estimates.

---

## 2. Database Schema (Flyway Migration V5)
Location: `backend/src/main/resources/db/migration/V5__supporting_modules_schema.sql`

1. **`patient_documents`**:
   - Stores document metadata (`title`, `category`, `original_filename`, `content_type`, `file_size_bytes`, `storage_key`, `notes`, `appointment_id`, `deleted_at`).
   - Categories (`DocumentCategory`): `LAB_REPORT`, `IMAGING_REPORT`, `PRESCRIPTION`, `CONSULTATION_NOTE`, `DISCHARGE_SUMMARY`, `REFERRAL`, `OTHER`.
2. **`notifications`**:
   - Stores in-app notifications (`recipient_user_id`, `type`, `title`, `message`, `channel`, `delivery_status`, `reference_type`, `reference_id`, `is_read`, `read_at`).

---

## 3. Module Architecture, Storage & Access Controls

### 3.1 Patient Documents (`/api/v1/documents`)
- **Storage Abstraction**: `DocumentStorageAdapter` interface backed by `LocalDocumentStorageAdapter` (stores binaries under `${swasthyapath.storage.local-dir:./storage/documents}` with path-traversal protection). Designed for drop-in replacement with S3/GCS object storage.
- **Access Control**:
  - `POST /api/v1/documents` (`PATIENT` only; validates max 10 MB size and allowed MIME types: PDF, JPEG, PNG, TXT).
  - `GET /api/v1/documents` (`PATIENT` only; returns active non-deleted records for the authenticated user).
  - `GET /api/v1/documents/{documentId}` & `GET /api/v1/documents/{documentId}/download`: Authenticated, owner-restricted (`doc.patientId == actor.id` or `PLATFORM_ADMIN`); never exposed via unrestricted public URLs.
  - `DELETE /api/v1/documents/{documentId}`: Deletes the stored binary via `DocumentStorageAdapter` and sets `deletedAt` timestamp per retention policy, recording an audit event.

### 3.2 Notifications (`/api/v1/notifications`)
- **In-App Persistence & Honesty**:
  - Appointment booking, rescheduling, cancellation, and status updates invoke `NotificationService.recordSafely(...)` so notification failures never abort primary booking transactions and sensitive clinical details are excluded from previews.
  - Records are persisted with `DeliveryStatus.RECORDED`.
- **External Channel Abstractions**:
  - `ExternalNotificationChannel` interface implemented by `NoOpEmailNotificationChannel` and `NoOpSmsNotificationChannel`, which explicitly return `DeliveryStatus.EXTERNAL_DISPATCH_SKIPPED` when no external provider is configured (never falsely claiming external delivery).
- **Endpoints**: `GET /api/v1/notifications`, `GET /api/v1/notifications/unread-count`, `POST /api/v1/notifications/{notificationId}/read` (owner-restricted).

### 3.3 Journey Planning (`/api/v1/journey`)
- **Endpoints**:
  - `GET /api/v1/journey/facilities/{facilityId}` (Public): Returns facility address, operating hours, accessibility info, coordinates, deterministic Google Maps & OpenStreetMap URLs, and an explicit logistical disclaimer.
  - `GET /api/v1/journey/appointments/{appointmentId}` (Authenticated): Enforces appointment participant/admin authorization and includes `bookingReference` and `scheduledStart`.
- **Anti-Fabrication**: Never fabricates travel times, transport prices, or accommodation availability.

---

## 4. Verification & Test Results
- **Command**: `mvn -f backend/pom.xml test`
- **Result**: **22 tests run, 0 failures, 0 errors, 0 skipped**.
- `SupportingFeaturesIntegrationTests`:
  - Verified multipart PDF upload, owner-only listing/download, `403 Forbidden` for cross-patient metadata/download/delete, `401 Unauthorized` for unauthenticated download, and `404 Not Found` after retention deletion.
  - Verified automatic in-app notification creation on appointment booking with `RECORDED` status, unread count, mark-as-read, and `403 Forbidden` on cross-user read attempts.
  - Verified public facility journey retrieval (with coordinates-based map links and disclaimer) and participant-restricted appointment journey retrieval.

---

## 5. Remaining Work
- Frontend UI tabs/views for patient documents, notifications bell/history, and journey links.
- External SMTP/SMS gateway adapters when production credentials are provisioned.
- Phase 09: Python AI integration service with strict safety validation boundaries.
