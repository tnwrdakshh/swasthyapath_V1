/**
 * Discovery Module.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Search and filter queries across medical specialties, providers, and facilities</li>
 *   <li>Location-based filtering and distance approximations</li>
 *   <li>Consultation fee and availability filtering</li>
 *   <li>Structured presentation of search results based strictly on verified data</li>
 * </ul>
 *
 * <p>Boundary constraints:
 * <ul>
 *   <li>Strictly read-only query module; does not modify provider or appointment records</li>
 *   <li>Popularity, reviews, or advertising spend must never bias clinical discovery</li>
 * </ul>
 */
package com.swasthyapath.discovery;
