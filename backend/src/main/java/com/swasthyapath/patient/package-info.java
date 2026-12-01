/**
 * Patient Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Patient profile management (name, date of birth, contact information)</li>
 *   <li>Patient preferences (preferred languages, notification channels)</li>
 *   <li>Mapping patient profiles to authenticated identity accounts</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Enforces object-level ownership: patients can only access their own profile records</li>
 *   <li>Does not perform appointment scheduling directly (delegates to Appointment module)</li>
 * </ul>
 */
package com.swasthyapath.patient;
