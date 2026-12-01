/**
 * AI Integration Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Integration adapter for external AI assistance service</li>
 *   <li>Converting natural-language patient queries into structured search criteria</li>
 *   <li>Educational explanations of medical specialties and healthcare roles</li>
 *   <li>Rigid input sanitization, data minimization, and prompt safety boundary enforcement</li>
 *   <li>Validating AI output and grounding responses in verified backend PostgreSQL data</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Strictly forbidden from making autonomous clinical diagnoses or prescribing medication</li>
 *   <li>Cannot create, confirm, or modify appointments or alter provider credentials</li>
 *   <li>All AI output is treated as untrusted external input</li>
 * </ul>
 */
package com.swasthyapath.ai;
