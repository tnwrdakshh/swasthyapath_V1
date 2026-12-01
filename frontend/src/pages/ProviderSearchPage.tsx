import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import type { ProviderSearchResult, Specialty, Page, ApiResponse } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';

export const ProviderSearchPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();

  const [providers, setProviders] = useState<ProviderSearchResult[]>([]);
  const [specialties, setSpecialties] = useState<Specialty[]>([]);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = searchParams.get('query') || '';
  const specialtySlug = searchParams.get('specialtySlug') || '';
  const city = searchParams.get('city') || '';
  const verificationStatus = searchParams.get('verificationStatus') || '';

  // Load specialties for dropdown filter
  useEffect(() => {
    async function fetchSpecialties() {
      try {
        const res = await apiClient<ApiResponse<Specialty[]>>('/specialties');
        setSpecialties(res.data);
      } catch {
        // Fallback gracefully
      }
    }
    fetchSpecialties();
  }, []);

  // Search providers based on current parameters
  useEffect(() => {
    async function executeSearch() {
      setLoading(true);
      setErrorMsg(null);
      try {
        const params = new URLSearchParams();
        if (query) params.set('query', query);
        if (specialtySlug) params.set('specialtySlug', specialtySlug);
        if (city) params.set('city', city);
        if (verificationStatus) params.set('verificationStatus', verificationStatus);
        params.set('page', '0');
        params.set('size', '20');

        const res = await apiClient<ApiResponse<Page<ProviderSearchResult>>>(
          `/discovery/providers?${params.toString()}`
        );
        setProviders(res.data.content);
      } catch (err) {
        if (err instanceof ApiError) {
          setErrorMsg(err.message);
        } else {
          setErrorMsg('Failed to search providers.');
        }
      } finally {
        setLoading(false);
      }
    }
    executeSearch();
  }, [query, specialtySlug, city, verificationStatus]);

  const updateParam = (key: string, value: string) => {
    const newParams = new URLSearchParams(searchParams);
    if (value) {
      newParams.set(key, value);
    } else {
      newParams.delete(key);
    }
    setSearchParams(newParams);
  };

  return (
    <div style={{ maxWidth: '1200px', margin: '2rem auto', padding: '0 1rem' }}>
      <div style={{ marginBottom: '2rem' }}>
        <h1 style={{ fontSize: '1.875rem', fontWeight: 700, marginBottom: '0.5rem' }}>
          Healthcare Provider Discovery
        </h1>
        <p style={{ color: 'var(--color-text-muted)', fontSize: '1rem' }}>
          Search qualified doctors and specialists across affiliated clinics and hospitals.
        </p>
      </div>

      {/* Filter Toolbar */}
      <div
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderRadius: 'var(--radius-lg)',
          padding: '1.25rem',
          border: '1px solid var(--color-border)',
          boxShadow: 'var(--shadow-sm)',
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
          gap: '1rem',
          marginBottom: '2rem',
        }}
      >
        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)', marginBottom: '0.25rem' }}>
            Doctor Name or Keyword
          </label>
          <input
            type="text"
            value={query}
            onChange={(e) => updateParam('query', e.target.value)}
            placeholder="e.g. Sharma, Cardiology..."
            style={{
              width: '100%',
              padding: '0.55rem 0.75rem',
              borderRadius: 'var(--radius-md)',
              border: '1px solid var(--color-border)',
              fontSize: '0.9rem',
              boxSizing: 'border-box',
            }}
          />
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)', marginBottom: '0.25rem' }}>
            Medical Specialty
          </label>
          <select
            value={specialtySlug}
            onChange={(e) => updateParam('specialtySlug', e.target.value)}
            style={{
              width: '100%',
              padding: '0.55rem 0.75rem',
              borderRadius: 'var(--radius-md)',
              border: '1px solid var(--color-border)',
              fontSize: '0.9rem',
              backgroundColor: '#fff',
              boxSizing: 'border-box',
            }}
          >
            <option value="">All Specialties</option>
            {specialties.map((s) => (
              <option key={s.id} value={s.slug}>
                {s.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)', marginBottom: '0.25rem' }}>
            City or Location
          </label>
          <input
            type="text"
            value={city}
            onChange={(e) => updateParam('city', e.target.value)}
            placeholder="e.g. Bengaluru, Mumbai..."
            style={{
              width: '100%',
              padding: '0.55rem 0.75rem',
              borderRadius: 'var(--radius-md)',
              border: '1px solid var(--color-border)',
              fontSize: '0.9rem',
              boxSizing: 'border-box',
            }}
          />
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)', marginBottom: '0.25rem' }}>
            Verification Status
          </label>
          <select
            value={verificationStatus}
            onChange={(e) => updateParam('verificationStatus', e.target.value)}
            style={{
              width: '100%',
              padding: '0.55rem 0.75rem',
              borderRadius: 'var(--radius-md)',
              border: '1px solid var(--color-border)',
              fontSize: '0.9rem',
              backgroundColor: '#fff',
              boxSizing: 'border-box',
            }}
          >
            <option value="">All Statuses</option>
            <option value="VERIFIED">Verified Only</option>
            <option value="PENDING">Pending Review</option>
          </select>
        </div>
      </div>

      {errorMsg && <AlertBanner type="danger" message={errorMsg} />}

      {/* Results Section */}
      {loading ? (
        <div style={{ display: 'flex', justifyContent: 'center', padding: '4rem 0' }}>
          <LoadingSpinner message="Searching healthcare providers..." />
        </div>
      ) : providers.length === 0 ? (
        <div
          style={{
            textAlign: 'center',
            padding: '3rem 1rem',
            backgroundColor: 'var(--color-bg-card)',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
          }}
        >
          <p style={{ color: 'var(--color-text-muted)', fontSize: '1rem', marginBottom: '1rem' }}>
            No healthcare providers match your current search filters.
          </p>
          <button
            onClick={() => setSearchParams(new URLSearchParams())}
            style={{
              backgroundColor: 'transparent',
              border: '1px solid var(--color-primary)',
              color: 'var(--color-primary)',
              padding: '0.5rem 1rem',
              borderRadius: 'var(--radius-md)',
              fontWeight: 600,
              cursor: 'pointer',
            }}
          >
            Clear Filters
          </button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          <div style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)' }}>
            Showing <strong>{providers.length}</strong> provider{providers.length === 1 ? '' : 's'} (ordered neutrally by date registered)
          </div>

          {providers.map((p) => (
            <div
              key={p.providerId}
              style={{
                backgroundColor: 'var(--color-bg-card)',
                borderRadius: 'var(--radius-lg)',
                padding: '1.5rem',
                border: '1px solid var(--color-border)',
                boxShadow: 'var(--shadow-sm)',
                display: 'flex',
                justifyContent: 'space-between',
                flexWrap: 'wrap',
                gap: '1.5rem',
                alignItems: 'center',
              }}
            >
              <div style={{ flex: '1 1 500px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.35rem', flexWrap: 'wrap' }}>
                  <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: 'var(--color-text-main)', margin: 0 }}>
                    {p.professionalName}
                  </h2>
                  <VerificationPill status={p.verificationStatus} />
                </div>

                <div style={{ color: 'var(--color-primary)', fontWeight: 600, fontSize: '0.925rem', marginBottom: '0.5rem' }}>
                  {p.professionalTitle} {p.yearsOfExperience ? `• ${p.yearsOfExperience} yrs experience` : ''}
                </div>

                {p.specialties && p.specialties.length > 0 && (
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginBottom: '0.75rem' }}>
                    {p.specialties.map((s) => (
                      <span
                        key={s.id}
                        style={{
                          backgroundColor: 'var(--color-bg-main)',
                          color: 'var(--color-text-muted)',
                          padding: '0.2rem 0.5rem',
                          borderRadius: '4px',
                          fontSize: '0.75rem',
                          border: '1px solid var(--color-border)',
                        }}
                      >
                        {s.name}
                      </span>
                    ))}
                  </div>
                )}

                {p.biography && (
                  <p
                    style={{
                      fontSize: '0.875rem',
                      color: 'var(--color-text-muted)',
                      lineHeight: '1.5',
                      margin: '0 0 0.75rem 0',
                    }}
                  >
                    {p.biography.length > 180 ? `${p.biography.substring(0, 180)}...` : p.biography}
                  </p>
                )}

                {p.facilityAssociations && p.facilityAssociations.length > 0 && (
                  <div style={{ fontSize: '0.825rem', color: 'var(--color-text-muted)' }}>
                    Practices at:{' '}
                    <strong>
                      {p.facilityAssociations.map((f) => f.facilityName).join(', ')}
                    </strong>
                  </div>
                )}
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem', minWidth: '160px' }}>
                <Link
                  to={`/providers/${p.providerId}`}
                  style={{
                    backgroundColor: 'var(--color-primary)',
                    color: '#ffffff',
                    padding: '0.65rem 1rem',
                    borderRadius: 'var(--radius-md)',
                    textDecoration: 'none',
                    fontWeight: 600,
                    fontSize: '0.875rem',
                    textAlign: 'center',
                  }}
                >
                  View Profile & Book
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
