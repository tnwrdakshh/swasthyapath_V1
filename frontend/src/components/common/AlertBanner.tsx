import React from 'react';

interface AlertBannerProps {
  type?: 'info' | 'success' | 'warning' | 'danger';
  title?: string;
  message: string;
  onClose?: () => void;
}

export const AlertBanner: React.FC<AlertBannerProps> = ({
  type = 'info',
  title,
  message,
  onClose,
}) => {
  const bgColors = {
    info: '#eff6ff',
    success: '#f0fdf4',
    warning: '#fefce8',
    danger: '#fef2f2',
  };

  const textColors = {
    info: '#1e40af',
    success: '#166534',
    warning: '#854d0e',
    danger: '#991b1b',
  };

  const borderColors = {
    info: '#bfdbfe',
    success: '#bbf7d0',
    warning: '#fef08a',
    danger: '#fecaca',
  };

  return (
    <div
      style={{
        backgroundColor: bgColors[type],
        color: textColors[type],
        border: `1px solid ${borderColors[type]}`,
        borderRadius: 'var(--radius-md)',
        padding: '0.875rem 1.25rem',
        marginBottom: '1rem',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'flex-start',
        lineHeight: '1.5',
      }}
      role="alert"
    >
      <div>
        {title && <div style={{ fontWeight: 600, marginBottom: '0.25rem' }}>{title}</div>}
        <div>{message}</div>
      </div>
      {onClose && (
        <button
          onClick={onClose}
          style={{
            background: 'none',
            border: 'none',
            cursor: 'pointer',
            color: 'inherit',
            fontSize: '1.25rem',
            lineHeight: 1,
            padding: '0 0 0 1rem',
          }}
          aria-label="Close"
        >
          &times;
        </button>
      )}
    </div>
  );
};
