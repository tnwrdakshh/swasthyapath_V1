import React from 'react';
import { Routes, Route } from 'react-router-dom';
import { MainLayout } from '../components/layout/MainLayout';
import { ProtectedRoute } from './ProtectedRoute';

import { HomePage } from '../pages/HomePage';
import { LoginPage } from '../pages/LoginPage';
import { RegisterPage } from '../pages/RegisterPage';
import { SpecialtyDirectoryPage } from '../pages/SpecialtyDirectoryPage';
import { ProviderSearchPage } from '../pages/ProviderSearchPage';
import { ProviderProfilePage } from '../pages/ProviderProfilePage';
import { FacilityInformationPage } from '../pages/FacilityInformationPage';
import { AppointmentBookingPage } from '../pages/AppointmentBookingPage';
import { AiAssistantPage } from '../pages/AiAssistantPage';
import { MyAppointmentsPage } from '../pages/MyAppointmentsPage';
import { PatientDashboardPage } from '../pages/PatientDashboardPage';
import { ProviderDashboardPage } from '../pages/ProviderDashboardPage';
import { FacilityDashboardPage } from '../pages/FacilityDashboardPage';
import { AccountSettingsPage } from '../pages/AccountSettingsPage';
import { HealthStatusPage } from '../pages/HealthStatusPage';
import { NotFoundPage } from '../pages/NotFoundPage';

export const AppRoutes: React.FC = () => {
  return (
    <Routes>
      <Route path="/" element={<MainLayout />}>
        {/* Public Routes */}
        <Route index element={<HomePage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
        <Route path="specialties" element={<SpecialtyDirectoryPage />} />
        <Route path="providers" element={<ProviderSearchPage />} />
        <Route path="providers/:providerId" element={<ProviderProfilePage />} />
        <Route path="facilities/:facilityId" element={<FacilityInformationPage />} />
        <Route path="booking/:providerId" element={<AppointmentBookingPage />} />
        <Route path="assistant" element={<AiAssistantPage />} />
        <Route path="health" element={<HealthStatusPage />} />

        {/* Protected Patient Routes */}
        <Route
          path="dashboard"
          element={
            <ProtectedRoute>
              <PatientDashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="appointments"
          element={
            <ProtectedRoute>
              <MyAppointmentsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="settings"
          element={
            <ProtectedRoute>
              <AccountSettingsPage />
            </ProtectedRoute>
          }
        />

        {/* Provider Portal Routes */}
        <Route
          path="provider/dashboard"
          element={
            <ProtectedRoute allowedRoles={['DOCTOR']}>
              <ProviderDashboardPage />
            </ProtectedRoute>
          }
        />

        {/* Facility Administration Portal Routes */}
        <Route
          path="facility/dashboard"
          element={
            <ProtectedRoute allowedRoles={['CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN']}>
              <FacilityDashboardPage />
            </ProtectedRoute>
          }
        />

        {/* Catch-all 404 */}
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
};
