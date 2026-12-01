import React from 'react';
import type { AppointmentStatus } from '../../types/api';

interface AppointmentStatusBadgeProps {
  status: AppointmentStatus;
}

export const AppointmentStatusBadge: React.FC<AppointmentStatusBadgeProps> = ({ status }) => {
  const styles: Record<AppointmentStatus, { bg: string; text: string; border: string }> = {
    CONFIRMED: { bg: '#dcfce7', text: '#15803d', border: '#86efac' },
    PENDING: { bg: '#fef3c7', text: '#b45309', border: '#fde047' },
    CANCELLED: { bg: '#fee2e2', text: '#b91c1c', border: '#fca5a5' },
    REJECTED: { bg: '#f3f4f6', text: '#4b5563', border: '#d1d5db' },
    COMPLETED: { bg: '#e0f2fe', text: '#0369a1', border: '#7dd3fc' },
    NO_SHOW: { bg: '#ffedd5', text: '#c2410c', border: '#fdba74' },
  };

  const current = styles[status] || { bg: '#f1f5f9', text: '#475569', border: '#cbd5e1' };

  return (
    <span
      style={{
        display: 'inline-block',
        padding: '0.25rem 0.65rem',
        borderRadius: 'var(--radius-sm)',
        fontSize: '0.75rem',
        fontWeight: 600,
        backgroundColor: current.bg,
        color: current.text,
        border: `1px solid ${current.border}`,
        letterSpacing: '0.025em',
      }}
    >
      {status}
    </span>
  );
};
