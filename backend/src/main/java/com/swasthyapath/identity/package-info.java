/**
 * Identity Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>User account registration, credential management, and password hashing</li>
 *   <li>Role-based access control (PATIENT, DOCTOR, CLINIC_ADMIN, HOSPITAL_ADMIN, PLATFORM_ADMIN)</li>
 *   <li>Authentication tokens and session security</li>
 *   <li>Account status lifecycle (ACTIVE, PENDING_VERIFICATION, SUSPENDED, DEACTIVATED)</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Provides user authentication and principal details to other modules via Spring Security Context</li>
 *   <li>Does not directly manage clinical or provider scheduling records</li>
 * </ul>
 */
package com.swasthyapath.identity;
