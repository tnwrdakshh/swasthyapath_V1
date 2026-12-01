import type { ReactElement } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import type { RoleName } from '../types/api';

interface ProtectedRouteProps {
  children: ReactElement;
  allowedRoles?: RoleName[];
}

export function ProtectedRoute({ children, allowedRoles }: ProtectedRouteProps) {
  const { user, isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '50vh' }}>
        <LoadingSpinner message="Checking authentication..." />
      </div>
    );
  }

  if (!isAuthenticated || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && allowedRoles.length > 0) {
    const hasPermission = user.roles.some((r) => allowedRoles.includes(r));
    if (!hasPermission) {
      return (
        <div style={{ maxWidth: '640px', margin: '3rem auto', padding: '0 1rem' }}>
          <AlertBanner
            type="danger"
            title="Access Denied"
            message={`Your account role (${user.roles.join(', ')}) is not authorized to access this portal.`}
          />
        </div>
      );
    }
  }

  return children;
}
