/**
 * Provider Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Healthcare professional profiles (qualifications, registration, title, experience)</li>
 *   <li>Medical specialty associations</li>
 *   <li>Provider credential verification lifecycle (PENDING, UNDER_REVIEW, VERIFIED, REJECTED, SUSPENDED, EXPIRED)</li>
 *   <li>Provider-facility relationship management</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Distinguishes between self-submitted and verified credential data</li>
 *   <li>Sensitive verification documents are restricted to platform administrators</li>
 * </ul>
 */
package com.swasthyapath.provider;
