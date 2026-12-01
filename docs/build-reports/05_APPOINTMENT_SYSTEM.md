# Build Report 05: Appointment and Availability Management System

## 1. Overview
This report documents the implementation of Phase 05 for **SwasthyaPath_V1**, delivering the core appointment and provider availability management system:
- Recurring weekly schedules and custom date-specific availabilities.
- Blocked dates and leave management.
- Dynamic slot materialization based on configured schedules and break intervals.
- Pessimistic write locking on discrete appointment slots (`SELECT ... FOR UPDATE`).
- Double-booking prevention with multi-layered database unique constraints and transaction isolation.
- Concurrent booking protection verified through multi-threaded tests.
- Appointment lifecycle: booking, confirmation, rescheduling, cancellation, and status transitions (`PENDING`, `CONFIRMED`, `CANCELLED`, `REJECTED`, `COMPLETED`, `NO_SHOW`).
- Audit logging of status transitions (`appointment_status_history`).

---

## 2. Scheduling Model & Database Architecture

### 2.1 Database Schema (Flyway Migration V4)
Location: `backend/src/main/resources/db/migration/V4__appointment_schema.sql`

1. **`provider_schedules`**:
   - Stores weekly repeating rules (`day_of_week`, `start_time`, `end_time`, `slot_duration_minutes`, `break_start_time`, `break_end_time`, `active`).
   - Foreign keys to `provider_profiles` and `healthcare_facilities`.
2. **`provider_date_availabilities`**:
   - Stores single-date overrides or extra clinics for specific calendar dates.
3. **`provider_blocked_dates`**:
   - Blocks appointments on specific dates across all facilities (if `facility_id` is null) or at a specific facility.
   - Unique constraint: `(provider_id, blocked_date, facility_id)`.
4. **`appointment_slots`**:
   - Explicit bookable slots created from schedules or date availabilities.
   - Statuses: `AVAILABLE`, `HELD`, `BOOKED`, `CANCELLED`.
   - Unique constraint: `uq_slot_interval (provider_id, facility_id, slot_date, start_time)`.
5. **`appointments`**:
   - Booked patient visits.
   - Unique constraint: `slot_id UNIQUE` (guarantees strictly one active appointment per slot at the database engine level).
   - Unique index: `booking_reference UNIQUE` (`SP-XXXXXXXX`).
6. **`appointment_status_history`**:
   - Append-only audit record of status transitions with reason and user audit metadata.

---

## 3. Transaction Strategy & Concurrency Control

### 3.1 Double-Booking Prevention Mechanism
1. **Pessimistic Locking**:
   - `AppointmentSlotRepository.findByIdWithLock(UUID id)` uses JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`).
   - Any concurrent request attempting to book the same slot blocks until the first transaction commits or rolls back.
2. **In-Transaction Availability Revalidation**:
   - Once the lock is acquired, the service verifies `slot.getStatus() == SlotStatus.AVAILABLE`. If another transaction already committed the slot as `BOOKED`, the blocked transaction immediately throws `ConflictException` (`409 Conflict`).
3. **Provider Verification Guard**:
   - Appointments cannot be booked with unverified providers (`provider.getVerificationStatus() == VerificationStatus.VERIFIED` is strictly required).
4. **Rescheduling Slot Atomic Handshake**:
   - Releases the previous slot (`AVAILABLE`) and acquires the target slot (`PESSIMISTIC_WRITE` -> `BOOKED`) within a single database transaction. If the new slot is unavailable, the entire transaction rolls back, preserving the original booking.
5. **Cancellation Slot Restoration**:
   - When an appointment is cancelled by a patient, doctor, or administrator, the associated `AppointmentSlot` is released back to `AVAILABLE`.

---

## 4. API Endpoints

### 4.1 Availability (`/api/v1/availability`)
- `POST /api/v1/availability/schedules` — Create weekly recurring schedule (Doctor only).
- `GET /api/v1/availability/schedules/providers/{providerId}` — Retrieve weekly schedules (Public).
- `POST /api/v1/availability/dates` — Create specific date availability (Doctor only).
- `POST /api/v1/availability/blocked-dates` — Block a specific date or holiday (Doctor only).
- `GET /api/v1/availability/blocked-dates/providers/{providerId}` — Retrieve blocked dates (Public).
- `GET /api/v1/availability/slots` — Retrieve available slots for a provider, facility, and date (Public).

### 4.2 Appointments (`/api/v1/appointments`)
- `POST /api/v1/appointments` — Book an available slot (Patient only).
- `GET /api/v1/appointments/me` — Patient / Doctor appointment history (Paged).
- `GET /api/v1/appointments/{appointmentId}` — Retrieve appointment details (Participant or Admin only).
- `POST /api/v1/appointments/{appointmentId}/reschedule` — Reschedule an appointment to a new slot.
- `POST /api/v1/appointments/{appointmentId}/cancel` — Cancel an appointment with a reason.
- `PATCH /api/v1/appointments/{appointmentId}/status` — Status transition management (`COMPLETED`, `NO_SHOW`, `REJECTED`) for Doctor or Admin.

---

## 5. Automated Tests and Verification
- Suite: `AppointmentIntegrationTests.java` + `ProviderFacilityIntegrationTests.java` + `IdentitySecurityIntegrationTests.java` + `SwasthyaPathArchitectureTests.java`.
- Results: **19 tests run, 0 failures, 0 errors, 0 skipped**.
  - `testCompleteAppointmentLifecycle`: Verified recurring schedule creation, slot generation, initial booking, duplicate slot rejection (409), slot rescheduling with old slot release, unauthorized cancellation prevention (403), valid cancellation, and terminal status invalid transition protection (400).
  - `testConcurrentBookingForSameSlot`: Ran multi-threaded concurrency test using `CountDownLatch` and `ExecutorService` with 2 simultaneous booking requests for a single slot. Result: **Exactly 1 success (`201 Created`) and 1 conflict (`409 Conflict`)**.
  - `testBlockedDateSuppression`: Confirmed blocked dates prevent slot generation and booking.

---

## 6. Known Limitations
- Walk-in / token queue management without appointments is out of scope for V1.
- SMS and email notification triggers are stubbed via status history; full external dispatch pipelines will be integrated in Phase 07.
