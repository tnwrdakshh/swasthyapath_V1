import React from 'react';

interface StatusBadgeProps {
  status: 'UP' | 'DOWN' | 'PENDING' | string;
}

export const StatusBadge: React.FC<StatusBadgeProps> = ({ status }) => {
  const normalized = status.toUpperCase();
  const badgeClass =
    normalized === 'UP' || normalized === 'ONLINE' || normalized === 'VERIFIED'
      ? 'badge badge-success'
      : normalized === 'PENDING' || normalized === 'WARNING'
      ? 'badge badge-warning'
      : 'badge badge-danger';

  return <span className={badgeClass}>{status}</span>;
};
