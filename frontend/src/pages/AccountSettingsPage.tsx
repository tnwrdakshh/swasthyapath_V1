import React from 'react';
import { useAuth } from '../context/AuthContext';

export const AccountSettingsPage: React.FC = () => {
  const { user } = useAuth();

  return (
    <div style={{ maxWidth: '700px', margin: '2rem auto', padding: '0 1rem' }}>
      <h1 style={{ fontSize: '1.875rem', fontWeight: 700, marginBottom: '0.5rem' }}>
        Account Settings
      </h1>
      <p style={{ color: 'var(--color-text-muted)', marginBottom: '2rem', fontSize: '0.95rem' }}>
        Manage your patient profile and authentication preferences.
      </p>

      <div
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderRadius: 'var(--radius-lg)',
          padding: '2rem',
          border: '1px solid var(--color-border)',
          boxShadow: 'var(--shadow-sm)',
          display: 'flex',
          flexDirection: 'column',
          gap: '1.25rem',
        }}
      >
        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', fontWeight: 600 }}>
            Full Name
          </label>
          <div style={{ fontSize: '1.1rem', fontWeight: 600, color: 'var(--color-text-main)' }}>
            {user?.fullName}
          </div>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', fontWeight: 600 }}>
            Email Address
          </label>
          <div style={{ fontSize: '1rem', color: 'var(--color-text-main)' }}>
            {user?.email}
          </div>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', fontWeight: 600 }}>
            Phone Number
          </label>
          <div style={{ fontSize: '1rem', color: 'var(--color-text-main)' }}>
            {user?.phone || 'Not provided'}
          </div>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', fontWeight: 600 }}>
            Account Role
          </label>
          <div style={{ fontSize: '0.9rem', color: 'var(--color-primary)', fontWeight: 600 }}>
            {user?.roles?.join(', ')}
          </div>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--color-text-muted)', textTransform: 'uppercase', fontWeight: 600 }}>
            Account Status
          </label>
          <div style={{ fontSize: '0.9rem', color: 'var(--color-success)', fontWeight: 600 }}>
            {user?.accountStatus}
          </div>
        </div>
      </div>
    </div>
  );
};
