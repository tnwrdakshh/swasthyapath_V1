import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export const Header: React.FC = () => {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header
      style={{
        backgroundColor: 'var(--color-bg-card)',
        borderBottom: '1px solid var(--color-border)',
        position: 'sticky',
        top: 0,
        zIndex: 50,
      }}
    >
      <div
        style={{
          maxWidth: '1200px',
          margin: '0 auto',
          padding: '0.875rem 1.5rem',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '1rem',
        }}
      >
        <Link
          to="/"
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.6rem',
            textDecoration: 'none',
            color: 'var(--color-text-main)',
          }}
        >
          <div
            style={{
              width: '32px',
              height: '32px',
              borderRadius: '8px',
              backgroundColor: 'var(--color-primary)',
              color: '#ffffff',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontWeight: 700,
              fontSize: '1.1rem',
            }}
          >
            SP
          </div>
          <div>
            <span style={{ fontWeight: 700, fontSize: '1.2rem', color: 'var(--color-primary)' }}>
              SwasthyaPath
            </span>
            <span
              style={{
                marginLeft: '0.5rem',
                fontSize: '0.7rem',
                backgroundColor: 'var(--color-secondary-light)',
                color: 'var(--color-secondary)',
                padding: '0.15rem 0.4rem',
                borderRadius: '4px',
                fontWeight: 600,
              }}
            >
              V1 Prototype
            </span>
          </div>
        </Link>

        <nav
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '1.25rem',
            fontSize: '0.925rem',
          }}
        >
          <Link
            to="/specialties"
            style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
          >
            Specialties
          </Link>
          <Link
            to="/providers"
            style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
          >
            Find Providers
          </Link>
          <Link
            to="/assistant"
            style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
          >
            Search Assistant
          </Link>

          {isAuthenticated ? (
            <>
              {user?.roles.includes('DOCTOR') && (
                <Link
                  to="/provider/dashboard"
                  style={{ textDecoration: 'none', color: 'var(--color-primary)', fontWeight: 600 }}
                >
                  Provider Portal
                </Link>
              )}
              {(user?.roles.includes('CLINIC_ADMIN') ||
                user?.roles.includes('HOSPITAL_ADMIN') ||
                user?.roles.includes('PLATFORM_ADMIN')) && (
                <Link
                  to="/facility/dashboard"
                  style={{ textDecoration: 'none', color: 'var(--color-secondary)', fontWeight: 600 }}
                >
                  Facility Portal
                </Link>
              )}
              {user?.roles.includes('PATIENT') && (
                <>
                  <Link
                    to="/dashboard"
                    style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
                  >
                    Dashboard
                  </Link>
                  <Link
                    to="/appointments"
                    style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
                  >
                    My Appointments
                  </Link>
                </>
              )}
              <Link
                to="/settings"
                style={{ textDecoration: 'none', color: 'var(--color-text-muted)', fontWeight: 500 }}
              >
                Settings
              </Link>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginLeft: '0.5rem' }}>
                <span
                  style={{
                    fontSize: '0.85rem',
                    color: 'var(--color-text-muted)',
                    backgroundColor: 'var(--color-bg-main)',
                    padding: '0.3rem 0.6rem',
                    borderRadius: 'var(--radius-sm)',
                    border: '1px solid var(--color-border)',
                  }}
                >
                  {user?.fullName.split(' ')[0]}
                </span>
                <button
                  onClick={handleLogout}
                  style={{
                    backgroundColor: 'transparent',
                    border: '1px solid var(--color-border)',
                    padding: '0.35rem 0.75rem',
                    borderRadius: 'var(--radius-sm)',
                    cursor: 'pointer',
                    fontSize: '0.85rem',
                    color: 'var(--color-text-muted)',
                  }}
                >
                  Logout
                </button>
              </div>
            </>
          ) : (
            <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
              <Link
                to="/login"
                style={{
                  textDecoration: 'none',
                  color: 'var(--color-text-main)',
                  fontWeight: 600,
                  padding: '0.4rem 0.85rem',
                }}
              >
                Log In
              </Link>
              <Link
                to="/register"
                style={{
                  textDecoration: 'none',
                  backgroundColor: 'var(--color-primary)',
                  color: '#ffffff',
                  fontWeight: 600,
                  padding: '0.4rem 0.85rem',
                  borderRadius: 'var(--radius-sm)',
                }}
              >
                Register
              </Link>
            </div>
          )}
        </nav>
      </div>
    </header>
  );
};
