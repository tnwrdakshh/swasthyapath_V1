import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import type { ApiResponse, ProviderSearchResult } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { AlertBanner } from '../components/common/AlertBanner';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { VerificationPill } from '../components/common/VerificationPill';

interface AiSearchAssistResponse {
  aiGenerated: boolean;
  aiStatus: string;
  emergencyDetected: boolean;
  emergencyGuidance?: string;
  explanation: string;
  disclaimer: string;
  appliedFilters: Record<string, string>;
  providers: ProviderSearchResult[];
}

export const AiAssistantPage: React.FC = () => {
  const [query, setQuery] = useState('');
  const [city, setCity] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [result, setResult] = useState<AiSearchAssistResponse | null>(null);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim()) return;

    setLoading(true);
    setErrorMsg(null);
    try {
      const res = await apiClient<ApiResponse<AiSearchAssistResponse>>('/ai/search-assist', {
        method: 'POST',
        body: JSON.stringify({
          query: query.trim(),
          city: city.trim() || null,
        }),
      });
      setResult(res.data);
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to reach navigation assistance.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: '960px', margin: '2rem auto', padding: '0 1rem' }}>
      <h1 style={{ fontSize: '1.85rem', fontWeight: 700, marginBottom: '0.5rem' }}>
        Navigation & Search Assistant
      </h1>
      <p style={{ color: 'var(--color-text-muted)', marginBottom: '1.5rem' }}>
        Describe what type of healthcare service or specialty you are looking for. Results are always grounded in verified backend provider records.
      </p>

      <AlertBanner
        type="info"
        message="This assistant helps structure provider searches and explain specialties. It does not diagnose conditions, recommend treatments, or prescribe medication."
      />

      <form
        onSubmit={handleSearch}
        style={{
          backgroundColor: 'var(--color-bg-card)',
          padding: '1.5rem',
          borderRadius: 'var(--radius-lg)',
          border: '1px solid var(--color-border)',
          marginBottom: '1.75rem',
          display: 'grid',
          gridTemplateColumns: '2fr 1fr auto',
          gap: '0.75rem',
          alignItems: 'center',
        }}
      >
        <input
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="e.g. heart checkup specialist, child vaccination..."
          required
          style={{ padding: '0.65rem 0.85rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
        />
        <input
          type="text"
          value={city}
          onChange={(e) => setCity(e.target.value)}
          placeholder="City (optional)"
          style={{ padding: '0.65rem 0.85rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
        />
        <button
          type="submit"
          disabled={loading}
          style={{
            backgroundColor: 'var(--color-primary)',
            color: '#fff',
            padding: '0.65rem 1.25rem',
            border: 'none',
            borderRadius: 'var(--radius-md)',
            fontWeight: 600,
            cursor: loading ? 'not-allowed' : 'pointer',
          }}
        >
          {loading ? 'Searching...' : 'Assist Search'}
        </button>
      </form>

      {errorMsg && <AlertBanner type="danger" message={errorMsg} onClose={() => setErrorMsg(null)} />}

      {loading && (
        <div style={{ display: 'flex', justifyContent: 'center', padding: '3rem 0' }}>
          <LoadingSpinner message="Validating query and searching verified providers..." />
        </div>
      )}

      {result && !loading && (
        <div>
          {result.emergencyDetected && result.emergencyGuidance && (
            <AlertBanner
              type="danger"
              title="Urgent Care Guidance"
              message={result.emergencyGuidance}
            />
          )}

          <div
            style={{
              backgroundColor: 'var(--color-bg-card)',
              padding: '1.25rem',
              borderRadius: 'var(--radius-lg)',
              border: '1px solid var(--color-border)',
              marginBottom: '1.5rem',
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.5rem' }}>
              <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>
                {result.aiGenerated ? 'AI-Generated Navigation Summary' : 'Backend Search Summary'}
              </span>
              <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', backgroundColor: 'var(--color-bg-main)', padding: '0.2rem 0.5rem', borderRadius: '4px' }}>
                Mode: {result.aiStatus}
              </span>
            </div>
            <p style={{ margin: '0 0 0.5rem 0', fontSize: '0.95rem' }}>{result.explanation}</p>
            <p style={{ margin: 0, fontSize: '0.8rem', color: 'var(--color-text-muted)' }}>{result.disclaimer}</p>
          </div>

          {!result.emergencyDetected && (
            <div>
              <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1rem' }}>
                Verified Providers ({result.providers.length})
              </h2>
              {result.providers.length === 0 ? (
                <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '2rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)', textAlign: 'center', color: 'var(--color-text-muted)' }}>
                  No verified providers matched these filters. Try broadening your search on the{' '}
                  <Link to="/providers" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>Provider Search</Link> page.
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                  {result.providers.map((p) => (
                    <div
                      key={p.providerId}
                      style={{
                        backgroundColor: 'var(--color-bg-card)',
                        padding: '1.25rem 1.5rem',
                        borderRadius: 'var(--radius-lg)',
                        border: '1px solid var(--color-border)',
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        flexWrap: 'wrap',
                        gap: '1rem',
                      }}
                    >
                      <div>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.25rem' }}>
                          <strong>{p.professionalName}</strong>
                          <VerificationPill status={p.verificationStatus} />
                        </div>
                        <div style={{ fontSize: '0.875rem', color: 'var(--color-primary)', fontWeight: 600 }}>
                          {p.professionalTitle}
                        </div>
                      </div>
                      <Link
                        to={`/providers/${p.providerId}`}
                        style={{
                          backgroundColor: 'var(--color-primary)',
                          color: '#fff',
                          padding: '0.5rem 1rem',
                          borderRadius: 'var(--radius-md)',
                          textDecoration: 'none',
                          fontWeight: 600,
                          fontSize: '0.875rem',
                        }}
                      >
                        View Profile
                      </Link>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
