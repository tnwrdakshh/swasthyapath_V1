import React from 'react';

interface VerificationPillProps {
  status: string;
}

export const VerificationPill: React.FC<VerificationPillProps> = ({ status }) => {
  const isVerified = status === 'VERIFIED';
  
  return (
    <span
      style={{
        display: 'inline-flex',
        alignItems: 'center',
        gap: '0.35rem',
        padding: '0.2rem 0.65rem',
        borderRadius: '9999px',
        fontSize: '0.75rem',
        fontWeight: 600,
        backgroundColor: isVerified ? '#dcfce7' : '#fef3c7',
        color: isVerified ? '#166534' : '#92400e',
        border: `1px solid ${isVerified ? '#86efac' : '#fde047'}`,
      }}
    >
      <span
        style={{
          width: '6px',
          height: '6px',
          borderRadius: '50%',
          backgroundColor: isVerified ? '#16a34a' : '#d97706',
        }}
      />
      {isVerified ? 'VERIFIED' : status}
    </span>
  );
};
