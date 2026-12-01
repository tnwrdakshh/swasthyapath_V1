/**
 * Document Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Patient medical document metadata management</li>
 *   <li>Categorization (laboratory reports, imaging, prescriptions, discharge summaries)</li>
 *   <li>Secure file reference storage abstractions</li>
 *   <li>Object-level access authorization for uploaded documents</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Does not automatically interpret clinical content or provide automated diagnosis</li>
 *   <li>Documents are never exposed via unauthenticated public URLs</li>
 * </ul>
 */
package com.swasthyapath.document;
