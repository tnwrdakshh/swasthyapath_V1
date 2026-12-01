package com.swasthyapath.identity.entity;

public enum RoleName {
    PATIENT,
    DOCTOR,
    CLINIC_ADMIN,
    HOSPITAL_ADMIN,
    PLATFORM_ADMIN;

    public boolean isPrivilegedRole() {
        return this == CLINIC_ADMIN || this == HOSPITAL_ADMIN || this == PLATFORM_ADMIN;
    }
}
