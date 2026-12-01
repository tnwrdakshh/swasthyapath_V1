# SwasthyaPath_V1 Database Documentation

## 1. Engine & Migration Strategy
- **Target Engine**: PostgreSQL 18.x / 16.x (tested offline via H2 2.3.232 in `MODE=PostgreSQL`).
- **Migration Tool**: Flyway 10.20.1 (`backend/src/main/resources/db/migration`).
- **JPA Validation**: `spring.jpa.hibernate.ddl-auto=validate` ensures entity mappings match Flyway DDL.

## 2. Flyway Migrations

| Version | File | Tables Created / Seeded |
|---|---|---|
| **V1** | `V1__initial_infrastructure.sql` | `audit_logs` |
| **V2** | `V2__identity_schema.sql` | `users`, `roles` (5 seeded roles), `user_roles`, `refresh_tokens` |
| **V3** | `V3__provider_facility_schema.sql` | `specialties` (12 seeded specialties), `healthcare_facilities`, `provider_profiles`, `provider_qualifications`, `provider_registrations`, `provider_specialties`, `provider_facilities` |
| **V4** | `V4__appointment_schema.sql` | `provider_schedules`, `provider_date_availabilities`, `provider_blocked_dates`, `appointment_slots`, `appointments`, `appointment_status_history` |
| **V5** | `V5__supporting_modules_schema.sql` | `patient_documents`, `notifications` |

## 3. Critical Integrity Constraints
- **Double-Booking Prevention**:
  - `appointment_slots`: `CONSTRAINT uq_slot_interval UNIQUE (provider_id, facility_id, slot_date, start_time)`
  - `appointments`: `slot_id UUID NOT NULL UNIQUE` (guarantees at most one appointment per discrete slot at the database level).
- **Provider & Facility Uniqueness**:
  - `provider_profiles.user_id` is `UNIQUE` (1:1 with `users`).
  - `provider_facilities`: `uq_provider_facility UNIQUE (provider_id, facility_id)`.
- **Audit & History**:
  - `appointment_status_history` records every status transition (`from_status`, `to_status`, `reason`, `changed_by_user_id`, `created_at`).
