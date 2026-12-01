/**
 * Notification Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>In-application notification storage and delivery</li>
 *   <li>Appointment reminders and status change alerts</li>
 *   <li>Integration abstractions for external email and SMS notification providers</li>
 *   <li>Notification history and read-state management</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Sensitive patient medical data must not be exposed in notification previews</li>
 *   <li>Failure of external delivery gateways must not abort primary booking transactions</li>
 * </ul>
 */
package com.swasthyapath.notification;
