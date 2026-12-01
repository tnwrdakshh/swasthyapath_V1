-- ==============================================================================
-- SwasthyaPath V1: Provider, Specialty, and Healthcare Facility Schema
-- Version: V3
-- Description: Specialties, healthcare facilities, provider profiles,
--              qualifications, registrations, and associations
-- ==============================================================================

CREATE TABLE IF NOT EXISTS specialties (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS healthcare_facilities (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    facility_type VARCHAR(50) NOT NULL,
    address_line VARCHAR(300) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    phone VARCHAR(30),
    email VARCHAR(255),
    operating_hours VARCHAR(255),
    accessibility_info TEXT,
    verification_status VARCHAR(30) NOT NULL,
    created_by_user_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_facility_creator FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_facilities_city_state ON healthcare_facilities(city, state);
CREATE INDEX IF NOT EXISTS idx_facilities_type ON healthcare_facilities(facility_type);
CREATE INDEX IF NOT EXISTS idx_facilities_verification ON healthcare_facilities(verification_status);

CREATE TABLE IF NOT EXISTS provider_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    professional_name VARCHAR(150) NOT NULL,
    professional_title VARCHAR(100) NOT NULL,
    years_of_experience INTEGER,
    biography TEXT,
    languages_spoken VARCHAR(255),
    verification_status VARCHAR(30) NOT NULL,
    verification_notes TEXT,
    verified_at TIMESTAMP WITH TIME ZONE,
    verified_by_user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_provider_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_provider_verifier FOREIGN KEY (verified_by_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_providers_verification ON provider_profiles(verification_status);

CREATE TABLE IF NOT EXISTS provider_qualifications (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    degree VARCHAR(120) NOT NULL,
    institution VARCHAR(200) NOT NULL,
    completion_year INTEGER,
    CONSTRAINT fk_qual_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS provider_registrations (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL UNIQUE,
    registration_number VARCHAR(100) NOT NULL,
    medical_council VARCHAR(200) NOT NULL,
    registration_year INTEGER,
    expiry_date DATE,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reg_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS provider_specialties (
    provider_id UUID NOT NULL,
    specialty_id UUID NOT NULL,
    PRIMARY KEY (provider_id, specialty_id),
    CONSTRAINT fk_ps_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_ps_specialty FOREIGN KEY (specialty_id) REFERENCES specialties(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS provider_facilities (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    facility_id UUID NOT NULL,
    relationship_type VARCHAR(50) NOT NULL,
    consultation_fee DECIMAL(10, 2),
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_provider_facility UNIQUE (provider_id, facility_id),
    CONSTRAINT fk_pf_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_pf_facility FOREIGN KEY (facility_id) REFERENCES healthcare_facilities(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_pf_provider ON provider_facilities(provider_id);
CREATE INDEX IF NOT EXISTS idx_pf_facility ON provider_facilities(facility_id);

-- Seed Initial Medical Specialties (Specification Section 6.3)
INSERT INTO specialties (id, name, slug, description) VALUES
    ('22222222-2222-2222-2222-222222222201', 'General Medicine', 'general-medicine', 'Primary care and non-surgical management of common adult health conditions and initial medical evaluation.'),
    ('22222222-2222-2222-2222-222222222202', 'Orthopaedics', 'orthopaedics', 'Care for conditions involving bones, joints, ligaments, tendons, muscles, and the musculoskeletal system.'),
    ('22222222-2222-2222-2222-222222222203', 'Dermatology', 'dermatology', 'Evaluation and care of skin, hair, and nail conditions.'),
    ('22222222-2222-2222-2222-222222222204', 'Cardiology', 'cardiology', 'Specialized medical care for heart and blood vessel conditions.'),
    ('22222222-2222-2222-2222-222222222205', 'Neurology', 'neurology', 'Medical care for conditions affecting the brain, spinal cord, and nervous system.'),
    ('22222222-2222-2222-2222-222222222206', 'Paediatrics', 'paediatrics', 'Medical care and developmental support for infants, children, and adolescents.'),
    ('22222222-2222-2222-2222-222222222207', 'Gynaecology', 'gynaecology', 'Women''s reproductive health, preventive screening, and maternal care.'),
    ('22222222-2222-2222-2222-222222222208', 'Ophthalmology', 'ophthalmology', 'Eye health, vision evaluation, and medical or surgical eye care.'),
    ('22222222-2222-2222-2222-222222222209', 'ENT', 'ent', 'Care for ear, nose, throat, and related head and neck conditions.'),
    ('22222222-2222-2222-2222-222222222210', 'Psychiatry', 'psychiatry', 'Mental health evaluation, therapy coordination, and psychiatric care.'),
    ('22222222-2222-2222-2222-222222222211', 'Oncology', 'oncology', 'Specialized consultation and care coordination for cancer treatment.'),
    ('22222222-2222-2222-2222-222222222212', 'Gastroenterology', 'gastroenterology', 'Care for conditions of the digestive system, liver, and gastrointestinal tract.');
