import React from 'react';
import { Link } from 'react-router-dom';

export const HomePage: React.FC = () => {
  return (
    <div>
      {/* Hero Section */}
      <section
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderBottom: '1px solid var(--color-border)',
          padding: '4rem 1.5rem',
          textAlign: 'center',
        }}
      >
        <div style={{ maxWidth: '800px', margin: '0 auto' }}>
          <div
            style={{
              display: 'inline-block',
              backgroundColor: 'var(--color-primary-light)',
              color: 'var(--color-primary-hover)',
              fontSize: '0.8rem',
              fontWeight: 700,
              padding: '0.35rem 0.85rem',
              borderRadius: '9999px',
              marginBottom: '1.25rem',
              letterSpacing: '0.05em',
            }}
          >
            HEALTHCARE NAVIGATION & COORDINATION
          </div>

          <h1
            style={{
              fontSize: '2.5rem',
              fontWeight: 800,
              color: 'var(--color-text-main)',
              lineHeight: '1.2',
              marginBottom: '1rem',
            }}
          >
            Access Verified Healthcare Without Uncertainty
          </h1>

          <p
            style={{
              fontSize: '1.15rem',
              color: 'var(--color-text-muted)',
              lineHeight: '1.6',
              marginBottom: '2rem',
            }}
          >
            SwasthyaPath connects patients with verified medical specialists and healthcare facilities across India.
            View genuine availability, book consultations, and coordinate healthcare journeys.
          </p>

          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center', flexWrap: 'wrap' }}>
            <Link
              to="/providers"
              style={{
                backgroundColor: 'var(--color-primary)',
                color: '#ffffff',
                padding: '0.85rem 1.75rem',
                borderRadius: 'var(--radius-md)',
                textDecoration: 'none',
                fontWeight: 700,
                fontSize: '1rem',
                boxShadow: 'var(--shadow-md)',
              }}
            >
              Find Healthcare Providers
            </Link>

            <Link
              to="/specialties"
              style={{
                backgroundColor: 'transparent',
                border: '1px solid var(--color-border)',
                color: 'var(--color-text-main)',
                padding: '0.85rem 1.75rem',
                borderRadius: 'var(--radius-md)',
                textDecoration: 'none',
                fontWeight: 600,
                fontSize: '1rem',
              }}
            >
              Specialty Directory
            </Link>
          </div>
        </div>
      </section>

      {/* Core Pillars */}
      <section style={{ maxWidth: '1100px', margin: '4rem auto', padding: '0 1.5rem' }}>
        <h2 style={{ fontSize: '1.75rem', fontWeight: 700, textAlign: 'center', marginBottom: '0.5rem' }}>
          Built for Transparency & Reliability
        </h2>
        <p style={{ color: 'var(--color-text-muted)', textAlign: 'center', maxWidth: '650px', margin: '0 auto 3rem auto' }}>
          We prioritize factual medical credentials and verified provider scheduling over advertising.
        </p>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '2rem' }}>
          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              padding: '2rem',
              border: '1px solid var(--color-border)',
              boxShadow: 'var(--shadow-sm)',
            }}
          >
            <div style={{ fontSize: '1.5rem', marginBottom: '0.75rem' }}>🏥</div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>
              Verified Facilities & Doctors
            </h3>
            <p style={{ color: 'var(--color-text-muted)', fontSize: '0.9rem', lineHeight: '1.6', margin: 0 }}>
              All professional registrations and hospital affiliations undergo strict administrative verification before receiving our verification badge.
            </p>
          </div>

          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              padding: '2rem',
              border: '1px solid var(--color-border)',
              boxShadow: 'var(--shadow-sm)',
            }}
          >
            <div style={{ fontSize: '1.5rem', marginBottom: '0.75rem' }}>📅</div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>
              Real-Time Availability
            </h3>
            <p style={{ color: 'var(--color-text-muted)', fontSize: '0.9rem', lineHeight: '1.6', margin: 0 }}>
              Slots come directly from doctors' active schedules. Concurrent booking protections ensure you never experience double-booked or phantom appointments.
            </p>
          </div>

          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              padding: '2rem',
              border: '1px solid var(--color-border)',
              boxShadow: 'var(--shadow-sm)',
            }}
          >
            <div style={{ fontSize: '1.5rem', marginBottom: '0.75rem' }}>⚖️</div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>
              Neutral Discovery
            </h3>
            <p style={{ color: 'var(--color-text-muted)', fontSize: '0.9rem', lineHeight: '1.6', margin: 0 }}>
              No sponsored rankings or paid doctor placements. Provider searches are ordered neutrally to help you find the right clinician purely based on your clinical need.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
};
