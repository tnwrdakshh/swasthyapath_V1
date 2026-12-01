import React, { useEffect, useState } from 'react';
import { healthApi } from '../api/healthApi';
import type { HealthResponse } from '../types/api';
import { StatusBadge } from '../components/common/StatusBadge';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const HealthStatusPage: React.FC = () => {
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [lastChecked, setLastChecked] = useState<string>('');

  const fetchHealth = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await healthApi.checkBackendHealth();
      setHealth(data);
      setLastChecked(new Date().toLocaleTimeString());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to connect to backend service');
      setHealth(null);
      setLastChecked(new Date().toLocaleTimeString());
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchHealth();
  }, []);

  return (
    <div style={{ maxWidth: '720px', margin: '0 auto', display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h1 style={{ fontSize: '1.5rem', marginBottom: '0.25rem' }}>System Health Status</h1>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.875rem' }}>
            Live communication check between React Frontend and Spring Boot REST Backend.
          </p>
        </div>
        <button
          onClick={fetchHealth}
          disabled={loading}
          className="btn btn-outline"
          style={{ cursor: loading ? 'not-allowed' : 'pointer' }}
        >
          {loading ? 'Checking...' : 'Refresh Status'}
        </button>
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner message="Checking backend health endpoint..." />
        ) : error ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <StatusBadge status="DOWN" />
              <span style={{ fontWeight: '600', color: 'var(--color-danger)' }}>
                Backend Service Unreachable
              </span>
            </div>
            <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)' }}>
              Error detail: <code>{error}</code>
            </p>
            <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)' }}>
              Ensure the Spring Boot backend is started on <code>http://localhost:8080</code>.
            </p>
          </div>
        ) : health ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
              <span style={{ fontSize: '1.125rem', fontWeight: '600' }}>Backend Service</span>
              <StatusBadge status={health.status} />
            </div>

            <div style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))',
              gap: '1rem',
              backgroundColor: 'var(--color-bg-main)',
              padding: '1rem',
              borderRadius: 'var(--radius-sm)'
            }}>
              <div>
                <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>Application</span>
                <strong>{health.application}</strong>
              </div>
              <div>
                <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>Version</span>
                <strong>{health.version}</strong>
              </div>
              <div>
                <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>Environment</span>
                <span style={{ textTransform: 'capitalize' }}>{health.environment}</span>
              </div>
              <div>
                <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>Timestamp</span>
                <span style={{ fontSize: '0.8rem' }}>{new Date(health.timestamp).toLocaleString()}</span>
              </div>
            </div>
          </div>
        ) : null}

        {lastChecked && (
          <div style={{ marginTop: '1rem', paddingTop: '0.75rem', borderTop: '1px solid var(--color-border)', fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>
            Last checked at: {lastChecked}
          </div>
        )}
      </div>
    </div>
  );
};
