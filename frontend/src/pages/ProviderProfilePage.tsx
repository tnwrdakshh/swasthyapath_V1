import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import type { ProviderProfile, ApiResponse } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';

export const ProviderProfilePage: React.FC = () => {
  const { providerId } = useParams<{ providerId: string }>();

  const [provider, setProvider] = useState<ProviderProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    async function fetchProvider() {
      if (!providerId) return;
      try {
        setLoading(true);
        const res = await apiClient<ApiResponse<ProviderProfile>>(`/providers/${providerId}`);
        setProvider(res.data);
      } catch (err) {
        if (err instanceof ApiError) {
          setErrorMsg(err.message);
        } else {
          setErrorMsg('Failed to load provider profile.');
        }
      } finally {
        setLoading(false);
      }
    }
    fetchProvider();
  }, [providerId]);

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem 0' }}>
        <LoadingSpinner message="Loading provider credentials and profile..." />
      </div>
    );
  }

  if (errorMsg || !provider) {
    return (
      <div style={{ maxWidth: '800px', margin: '2rem auto', padding: '0 1rem' }}>
        <AlertBanner type="danger" message={errorMsg || 'Provider profile not found.'} />
        <Link to="/providers" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>
          &larr; Back to Provider Search
        </Link>
      </div>
    );
  }

  return (
    <div style={{ maxWidth: '1000px', margin: '2rem auto', padding: '0 1rem' }}>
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

      {/* Profile Header Card */}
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
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.5rem' }}>
              <h1 style={{ fontSize: '1.75rem', fontWeight: 700, margin: 0 }}>
                {provider.professionalName}
              </h1>
              <VerificationPill status={provider.verificationStatus} />
            </div>

            <p style={{ fontSize: '1.05rem', color: 'var(--color-primary)', fontWeight: 600, margin: '0 0 0.5rem 0' }}>
              {provider.professionalTitle} {provider.yearsOfExperience ? `• ${provider.yearsOfExperience} Years Clinical Experience` : ''}
            </p>

            {provider.languagesSpoken && (
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0 }}>
                Languages: <strong>{provider.languagesSpoken}</strong>
              </p>
            )}
          </div>

          <div>
            <Link
              to={`/booking/${provider.id}`}
              style={{
                display: 'inline-block',
                backgroundColor: 'var(--color-primary)',
                color: '#ffffff',
                padding: '0.75rem 1.5rem',
                borderRadius: 'var(--radius-md)',
                textDecoration: 'none',
                fontWeight: 600,
                fontSize: '0.95rem',
              }}
            >
              Book an Appointment
            </Link>
          </div>
        </div>

        {/* Specialties */}
        {provider.specialties && provider.specialties.length > 0 && (
          <div style={{ marginTop: '1.25rem', display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
            {provider.specialties.map((s) => (
              <span
                key={s.id}
                style={{
                  backgroundColor: 'var(--color-primary-light)',
                  color: 'var(--color-primary-hover)',
                  padding: '0.25rem 0.65rem',
                  borderRadius: 'var(--radius-sm)',
                  fontSize: '0.8rem',
                  fontWeight: 600,
                }}
              >
                {s.name}
              </span>
            ))}
          </div>
        )}
      </div>

      {/* Grid: Bio, Qualifications, Affiliations */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '1.5rem' }}>
        {/* Left Column: Biography & Qualifications */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          {provider.biography && (
            <div
              style={{
                backgroundColor: 'var(--color-bg-card)',
                borderRadius: 'var(--radius-lg)',
                padding: '1.5rem',
                border: '1px solid var(--color-border)',
              }}
            >
              <h2 style={{ fontSize: '1.15rem', fontWeight: 600, marginBottom: '0.75rem' }}>
                Professional Biography
              </h2>
              <p style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', lineHeight: '1.6', margin: 0 }}>
                {provider.biography}
              </p>
            </div>
          )}

          {/* Education & Qualifications */}
          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              padding: '1.5rem',
              border: '1px solid var(--color-border)',
            }}
          >
            <h2 style={{ fontSize: '1.15rem', fontWeight: 600, marginBottom: '0.75rem' }}>
              Academic Qualifications
            </h2>
            {provider.qualifications && provider.qualifications.length > 0 ? (
              <ul style={{ margin: 0, paddingLeft: '1.25rem', color: 'var(--color-text-muted)', fontSize: '0.9rem', lineHeight: '1.6' }}>
                {provider.qualifications.map((q, idx) => (
                  <li key={idx}>
                    <strong style={{ color: 'var(--color-text-main)' }}>{q.degree}</strong> &mdash; {q.institution} ({q.completionYear})
                  </li>
                ))}
              </ul>
            ) : (
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0 }}>
                Qualifications pending verification.
              </p>
            )}
          </div>

          {/* Medical Registration */}
          {provider.registration && (
            <div
              style={{
                backgroundColor: 'var(--color-bg-card)',
                borderRadius: 'var(--radius-lg)',
                padding: '1.5rem',
                border: '1px solid var(--color-border)',
              }}
            >
              <h2 style={{ fontSize: '1.15rem', fontWeight: 600, marginBottom: '0.75rem' }}>
                Medical Council Registration
              </h2>
              <div style={{ fontSize: '0.9rem', color: 'var(--color-text-muted)', lineHeight: '1.5' }}>
                <div>Council: <strong>{provider.registration.medicalCouncil}</strong></div>
                <div>Reg Number: <strong>{provider.registration.registrationNumber}</strong></div>
                {provider.registration.registrationYear && (
                  <div>Year of Registration: <strong>{provider.registration.registrationYear}</strong></div>
                )}
              </div>
            </div>
          )}
        </div>

        {/* Right Column: Practice Locations / Facilities */}
        <div>
          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              borderRadius: 'var(--radius-lg)',
              padding: '1.5rem',
              border: '1px solid var(--color-border)',
            }}
          >
            <h2 style={{ fontSize: '1.15rem', fontWeight: 600, marginBottom: '1rem' }}>
              Practicing Facilities & Clinics
            </h2>

            {provider.facilityAssociations && provider.facilityAssociations.length > 0 ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                {provider.facilityAssociations.map((f) => (
                  <div
                    key={f.facilityId}
                    style={{
                      padding: '1rem',
                      borderRadius: 'var(--radius-md)',
                      backgroundColor: 'var(--color-bg-main)',
                      border: '1px solid var(--color-border)',
                    }}
                  >
                    <div style={{ fontWeight: 600, fontSize: '1rem', marginBottom: '0.25rem' }}>
                      <Link to={`/facilities/${f.facilityId}`} style={{ color: 'var(--color-text-main)', textDecoration: 'none' }}>
                        {f.facilityName} &rarr;
                      </Link>
                    </div>
                    <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)', marginBottom: '0.5rem' }}>
                      Role: {f.relationshipType.replace('_', ' ')}
                    </div>
                    {f.consultationFee !== undefined && (
                      <div style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--color-secondary)' }}>
                        Consultation Fee: {f.currency || 'INR'} {f.consultationFee}
                      </div>
                    )}
                    <div style={{ marginTop: '0.75rem' }}>
                      <Link
                        to={`/booking/${provider.id}?facilityId=${f.facilityId}`}
                        style={{
                          fontSize: '0.825rem',
                          color: 'var(--color-primary)',
                          fontWeight: 600,
                          textDecoration: 'none',
                        }}
                      >
                        Check slots at this facility &rarr;
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0 }}>
                No affiliated clinics currently listed.
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
