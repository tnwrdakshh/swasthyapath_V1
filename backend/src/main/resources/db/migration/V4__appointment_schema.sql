-- ==============================================================================
-- SwasthyaPath V1: Appointment and Availability Schema
-- Version: V4
-- Description: Provider schedules, specific dates, blocked dates, appointment slots,
--              appointments, and appointment status history.
-- ==============================================================================

-- 1. Weekly Schedules (Recurring availability rules)
CREATE TABLE IF NOT EXISTS provider_schedules (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    facility_id UUID NOT NULL,
    day_of_week VARCHAR(20) NOT NULL, -- MONDAY, TUESDAY, etc.
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_duration_minutes INTEGER NOT NULL DEFAULT 30,
    break_start_time TIME,
    break_end_time TIME,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedules_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_schedules_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_schedules_provider ON provider_schedules(provider_id);
CREATE INDEX IF NOT EXISTS idx_schedules_facility ON provider_schedules(facility_id);

-- 2. Specific Date Availability (Overrides or additions for specific dates)
CREATE TABLE IF NOT EXISTS provider_date_availabilities (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    facility_id UUID NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_duration_minutes INTEGER NOT NULL DEFAULT 30,
    break_start_time TIME,
    break_end_time TIME,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_date_avail_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_date_avail_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_date_avail_provider_date ON provider_date_availabilities(provider_id, available_date);

-- 3. Blocked Dates / Leaves
CREATE TABLE IF NOT EXISTS provider_blocked_dates (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    facility_id UUID, -- NULL means blocked across all facilities
    blocked_date DATE NOT NULL,
    reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_blocked_dates_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_blocked_dates_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE SET NULL,
    CONSTRAINT uq_provider_blocked_date UNIQUE (provider_id, blocked_date, facility_id)
);

CREATE INDEX IF NOT EXISTS idx_blocked_dates_provider_date ON provider_blocked_dates(provider_id, blocked_date);

-- 4. Appointment Slots (Generated discrete slots)
CREATE TABLE IF NOT EXISTS appointment_slots (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    facility_id UUID NOT NULL,
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE', -- AVAILABLE, HELD, BOOKED, CANCELLED
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_slots_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_slots_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE CASCADE,
    CONSTRAINT uq_slot_interval UNIQUE (provider_id, facility_id, slot_date, start_time)
);

CREATE INDEX IF NOT EXISTS idx_slots_query ON appointment_slots(provider_id, facility_id, slot_date, status);

-- 5. Appointments
CREATE TABLE IF NOT EXISTS appointments (
    id UUID PRIMARY KEY,
    booking_reference VARCHAR(32) NOT NULL UNIQUE,
    patient_id UUID NOT NULL,
    provider_id UUID NOT NULL,
    facility_id UUID NOT NULL,
    slot_id UUID NOT NULL UNIQUE, -- Strictly one appointment per slot
    scheduled_start TIMESTAMP WITH TIME ZONE NOT NULL,
    scheduled_end TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED', -- PENDING, CONFIRMED, CANCELLED, REJECTED, COMPLETED, NO_SHOW
    reason_for_visit VARCHAR(500),
    cancellation_reason VARCHAR(500),
    cancelled_by_user_id UUID,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_slot FOREIGN KEY (slot_id) REFERENCES appointment_slots(id)
);

CREATE INDEX IF NOT EXISTS idx_appointments_patient ON appointments(patient_id);
CREATE INDEX IF NOT EXISTS idx_appointments_provider ON appointments(provider_id);
CREATE INDEX IF NOT EXISTS idx_appointments_facility ON appointments(facility_id);
CREATE INDEX IF NOT EXISTS idx_appointments_status ON appointments(status);
CREATE INDEX IF NOT EXISTS idx_appointments_schedule ON appointments(scheduled_start);

-- 6. Appointment Status History
CREATE TABLE IF NOT EXISTS appointment_status_history (
    id UUID PRIMARY KEY,
    appointment_id UUID NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    reason VARCHAR(500),
    changed_by_user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_history_appointment ON appointment_status_history(appointment_id);
