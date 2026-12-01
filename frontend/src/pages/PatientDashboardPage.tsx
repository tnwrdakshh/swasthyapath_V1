import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import type { Appointment, Page, ApiResponse } from '../types/api';
import { apiClient } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AppointmentStatusBadge } from '../components/common/AppointmentStatusBadge';

export const PatientDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [upcoming, setUpcoming] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadAppointments() {
      try {
        setLoading(true);
        const res = await apiClient<ApiResponse<Page<Appointment>>>('/appointments/me?page=0&size=5');
        // Filter upcoming confirmed
        const active = res.data.content.filter(
          (a) => a.status === 'CONFIRMED' || a.status === 'PENDING'
        );
        setUpcoming(active);
      } catch {
        // Handled silently
      } finally {
        setLoading(false);
      }
    }
    loadAppointments();
  }, []);

  const formatDate = (isoString: string) => {
    return new Date(isoString).toLocaleString('en-IN', {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div style={{ maxWidth: '1100px', margin: '2rem auto', padding: '0 1rem' }}>
      {/* Welcome Banner */}
      <div
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderRadius: 'var(--radius-lg)',
          padding: '2rem',
          border: '1px solid var(--color-border)',
          boxShadow: 'var(--shadow-sm)',
          marginBottom: '2rem',
        }}
      >
        <h1 style={{ fontSize: '1.75rem', fontWeight: 700, margin: '0 0 0.5rem 0' }}>
          Hello, {user?.fullName}
        </h1>
        <p style={{ color: 'var(--color-text-muted)', margin: 0, fontSize: '1rem' }}>
          Welcome to your healthcare coordination dashboard. Discover verified providers, view appointments, and coordinate consultations.
        </p>
      </div>

      {/* Quick Action Tiles */}
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))',
          gap: '1.25rem',
          marginBottom: '2.5rem',
        }}
      >
        <Link
          to="/providers"
          style={{
            backgroundColor: 'var(--color-bg-card)',
            padding: '1.5rem',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
            textDecoration: 'none',
            color: 'inherit',
            boxShadow: 'var(--shadow-sm)',
          }}
        >
          <div style={{ color: 'var(--color-primary)', fontWeight: 700, fontSize: '1.15rem', marginBottom: '0.5rem' }}>
            Find Healthcare Providers &rarr;
          </div>
          <p style={{ margin: 0, fontSize: '0.875rem', color: 'var(--color-text-muted)', lineHeight: '1.5' }}>
            Search doctors by clinical specialty, city location, and verified hospital affiliation.
          </p>
        </Link>

        <Link
          to="/specialties"
          style={{
            backgroundColor: 'var(--color-bg-card)',
            padding: '1.5rem',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
            textDecoration: 'none',
            color: 'inherit',
            boxShadow: 'var(--shadow-sm)',
          }}
        >
          <div style={{ color: 'var(--color-secondary)', fontWeight: 700, fontSize: '1.15rem', marginBottom: '0.5rem' }}>
            Specialty Directory &rarr;
          </div>
          <p style={{ margin: 0, fontSize: '0.875rem', color: 'var(--color-text-muted)', lineHeight: '1.5' }}>
            Explore standardized clinical specialties to determine which specialist fits your health query.
          </p>
        </Link>

        <Link
          to="/appointments"
          style={{
            backgroundColor: 'var(--color-bg-card)',
            padding: '1.5rem',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
            textDecoration: 'none',
            color: 'inherit',
            boxShadow: 'var(--shadow-sm)',
          }}
        >
          <div style={{ color: 'var(--color-text-main)', fontWeight: 700, fontSize: '1.15rem', marginBottom: '0.5rem' }}>
            My Appointments &rarr;
          </div>
          <p style={{ margin: 0, fontSize: '0.875rem', color: 'var(--color-text-muted)', lineHeight: '1.5' }}>
            Manage upcoming bookings, review past consultations, and handle cancellations.
          </p>
        </Link>
      </div>

      {/* Upcoming Consultations */}
      <div>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <h2 style={{ fontSize: '1.35rem', fontWeight: 700, margin: 0 }}>
            Upcoming Consultations
          </h2>
          <Link to="/appointments" style={{ fontSize: '0.875rem', color: 'var(--color-primary)', fontWeight: 600 }}>
            View All &rarr;
          </Link>
        </div>

        {loading ? (
          <div style={{ padding: '2rem 0', textAlign: 'center' }}>
            <LoadingSpinner message="Checking upcoming visits..." />
          </div>
        ) : upcoming.length === 0 ? (
          <div
            style={{
              padding: '2rem',
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              border: '1px solid var(--color-border)',
              color: 'var(--color-text-muted)',
              fontSize: '0.95rem',
              textAlign: 'center',
            }}
          >
            No upcoming appointments scheduled.{' '}
            <Link to="/providers" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>
              Search providers now
            </Link>.
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            {upcoming.map((a) => (
              <div
                key={a.id}
                style={{
                  backgroundColor: 'var(--color-bg-card)',
                  borderRadius: 'var(--radius-lg)',
                  padding: '1.25rem 1.5rem',
                  border: '1px solid var(--color-border)',
                  boxShadow: 'var(--shadow-sm)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: '1rem',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.25rem' }}>
                    <AppointmentStatusBadge status={a.status} />
                    <span style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)' }}>
                      Ref: {a.bookingReference}
                    </span>
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '1.1rem', color: 'var(--color-text-main)' }}>
                    {a.providerName}
                  </div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--color-primary)', fontWeight: 600 }}>
                    {a.facilityName}
                  </div>
                </div>

                <div>
                  <div style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--color-text-main)' }}>
                    {formatDate(a.scheduledStart)}
                  </div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)' }}>
                    {a.facilityAddress}
                  </div>
                </div>

                <Link
                  to="/appointments"
                  style={{
                    fontSize: '0.85rem',
                    color: 'var(--color-primary)',
                    fontWeight: 600,
                    textDecoration: 'none',
                  }}
                >
                  Manage &rarr;
                </Link>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
