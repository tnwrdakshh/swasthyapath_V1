import React from 'react';

export const Footer: React.FC = () => {
  return (
    <footer style={{
      backgroundColor: '#ffffff',
      borderTop: '1px solid var(--color-border)',
      padding: '1.5rem 0',
      marginTop: 'auto',
      color: 'var(--color-text-muted)',
      fontSize: '0.875rem'
    }}>
      <div className="container" style={{
        display: 'flex',
        flexDirection: 'column',
        gap: '0.5rem',
        alignItems: 'center',
        textAlign: 'center'
      }}>
        <p>
          <strong>SwasthyaPath</strong> — Healthcare Navigation &amp; Patient Coordination Platform
        </p>
        <p style={{ fontSize: '0.8rem', color: '#64748b' }}>
          Notice: Controlled prototype for technical evaluation. Not intended for clinical emergency use.
        </p>
      </div>
    </footer>
  );
};
