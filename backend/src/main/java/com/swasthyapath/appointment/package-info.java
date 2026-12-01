/**
 * Appointment Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Provider availability rules and schedule definitions</li>
 *   <li>Appointment slot calculation and status management</li>
 *   <li>Transactional booking, cancellation, and rescheduling</li>
 *   <li>Concurrency control ensuring slot exclusivity and preventing double-booking</li>
 *   <li>Lifecycle audit tracking (PENDING, CONFIRMED, CANCELLED, REJECTED, COMPLETED, NO_SHOW)</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Single source of truth for booking exclusivity; frontend is never trusted for locking</li>
 *   <li>Requires explicit transactional consistency at database level</li>
 * </ul>
 */
package com.swasthyapath.appointment;
