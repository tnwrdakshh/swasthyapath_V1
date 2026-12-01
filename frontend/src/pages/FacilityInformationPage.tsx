import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import type { HealthcareFacility, ApiResponse } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';

export const FacilityInformationPage: React.FC = () => {
  const { facilityId } = useParams<{ facilityId: string }>();

  const [facility, setFacility] = useState<HealthcareFacility | null>(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    async function fetchFacility() {
      if (!facilityId) return;
      try {
        setLoading(true);
        const res = await apiClient<ApiResponse<HealthcareFacility>>(`/facilities/${facilityId}`);
        setFacility(res.data);
      } catch (err) {
        if (err instanceof ApiError) {
          setErrorMsg(err.message);
        } else {
          setErrorMsg('Failed to load facility information.');
        }
      } finally {
        setLoading(false);
      }
    }
    fetchFacility();
  }, [facilityId]);

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem 0' }}>
        <LoadingSpinner message="Loading healthcare facility details..." />
      </div>
    );
  }

  if (errorMsg || !facility) {
    return (
      <div style={{ maxWidth: '800px', margin: '2rem auto', padding: '0 1rem' }}>
        <AlertBanner type="danger" message={errorMsg || 'Facility not found.'} />
        <Link to="/providers" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>
          &larr; Back to Provider Search
        </Link>
      </div>
    );
  }

  return (
    <div style={{ maxWidth: '900px', margin: '2rem auto', padding: '0 1rem' }}>
      <Link
        to="/providers"
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: '0.4rem',
          color: 'var(--color-text-muted)',
          textDecoration: 'none',
          fontSize: '0.875rem',
          marginBottom: '1.25rem',
        }}
      >
        &larr; Back to Search
      </Link>

      <div
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderRadius: 'var(--radius-lg)',
          padding: '2rem',
          border: '1px solid var(--color-border)',
          boxShadow: 'var(--shadow-sm)',
          marginBottom: '1.5rem',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.5rem' }}>
          <h1 style={{ fontSize: '1.75rem', fontWeight: 700, margin: 0 }}>
            {facility.name}
          </h1>
          <VerificationPill status={facility.verificationStatus} />
        </div>

        <div style={{ color: 'var(--color-primary)', fontWeight: 600, fontSize: '1rem', marginBottom: '1rem' }}>
          {facility.facilityType.replace(/_/g, ' ')}
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1.25rem', marginTop: '1.5rem' }}>
          <div>
            <h3 style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', marginBottom: '0.35rem' }}>
              Address & Location
            </h3>
            <p style={{ margin: 0, fontSize: '0.95rem', lineHeight: '1.5' }}>
              {facility.addressLine}<br />
              {facility.city}, {facility.state} {facility.postalCode ? `- ${facility.postalCode}` : ''}
            </p>
          </div>

          <div>
            <h3 style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', marginBottom: '0.35rem' }}>
              Contact Details
            </h3>
            <p style={{ margin: 0, fontSize: '0.95rem', lineHeight: '1.5' }}>
              Phone: {facility.phone || 'Not specified'}<br />
              Email: {facility.email || 'Not specified'}
            </p>
          </div>

          <div>
            <h3 style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', marginBottom: '0.35rem' }}>
              Operating Hours
            </h3>
            <p style={{ margin: 0, fontSize: '0.95rem', lineHeight: '1.5' }}>
              {facility.operatingHours || 'Standard daytime operations'}
            </p>
          </div>

          {facility.accessibilityInfo && (
            <div>
              <h3 style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', marginBottom: '0.35rem' }}>
                Accessibility
              </h3>
              <p style={{ margin: 0, fontSize: '0.95rem', lineHeight: '1.5' }}>
                {facility.accessibilityInfo}
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
