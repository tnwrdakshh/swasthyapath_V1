import React, { useEffect, useState } from 'react';
import type {
  ApiResponse,
  Appointment,
  AppointmentStatus,
  FacilityProvider,
  FacilityType,
  HealthcareFacility,
  Page,
  ProviderSchedule,
  ProviderSearchResult,
} from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';
import { AppointmentStatusBadge } from '../components/common/AppointmentStatusBadge';

type FacilityTab = 'overview' | 'profile' | 'providers' | 'schedules' | 'appointments';

const FACILITY_TYPES: FacilityType[] = [
  'HOSPITAL',
  'CLINIC',
  'COMMUNITY_HEALTH_CENTRE',
  'PRIMARY_HEALTH_CENTRE',
  'DIAGNOSTIC_CENTRE',
];

const DAYS_OF_WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

export const FacilityDashboardPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<FacilityTab>('overview');
  const [facilities, setFacilities] = useState<HealthcareFacility[]>([]);
  const [selectedFacilityId, setSelectedFacilityId] = useState<string>('');
  const [creatingNew, setCreatingNew] = useState(false);

  const [facilityProviders, setFacilityProviders] = useState<FacilityProvider[]>([]);
  const [directoryProviders, setDirectoryProviders] = useState<ProviderSearchResult[]>([]);
  const [schedules, setSchedules] = useState<ProviderSchedule[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  // Facility profile form
  const [facName, setFacName] = useState('');
  const [facType, setFacType] = useState<FacilityType>('CLINIC');
  const [addressLine, setAddressLine] = useState('');
  const [city, setCity] = useState('');
  const [stateName, setStateName] = useState('');
  const [postalCode, setPostalCode] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [operatingHours, setOperatingHours] = useState('');
  const [accessibilityInfo, setAccessibilityInfo] = useState('');

  // Provider association form
  const [assocProviderId, setAssocProviderId] = useState('');
  const [assocRole, setAssocRole] = useState('CONSULTANT');
  const [assocFee, setAssocFee] = useState('500');

  // Schedule administration form
  const [schedProviderId, setSchedProviderId] = useState('');
  const [schedDay, setSchedDay] = useState('MONDAY');
  const [schedStart, setSchedStart] = useState('09:00');
  const [schedEnd, setSchedEnd] = useState('13:00');
  const [schedDuration, setSchedDuration] = useState(30);

  const selectedFacility = facilities.find((f) => f.id === selectedFacilityId) || null;

  const populateFacilityForm = (f: HealthcareFacility | null) => {
    if (!f) {
      setFacName('');
      setFacType('CLINIC');
      setAddressLine('');
      setCity('');
      setStateName('');
      setPostalCode('');
      setPhone('');
      setEmail('');
      setOperatingHours('');
      setAccessibilityInfo('');
      return;
    }
    setFacName(f.name);
    setFacType(f.facilityType);
    setAddressLine(f.addressLine);
    setCity(f.city);
    setStateName(f.state);
    setPostalCode(f.postalCode || '');
    setPhone(f.phone || '');
    setEmail(f.email || '');
    setOperatingHours(f.operatingHours || '');
    setAccessibilityInfo(f.accessibilityInfo || '');
  };

  const loadFacilitiesAndDirectory = async () => {
    setLoading(true);
    setErrorMsg(null);
    try {
      const [facRes, dirRes] = await Promise.all([
        apiClient<ApiResponse<HealthcareFacility[]>>('/facilities/me'),
        apiClient<ApiResponse<Page<ProviderSearchResult>>>('/discovery/providers?page=0&size=50'),
      ]);
      setFacilities(facRes.data);
      setDirectoryProviders(dirRes.data.content);
      if (dirRes.data.content.length > 0) {
        setAssocProviderId((prev) => prev || dirRes.data.content[0].providerId);
      }

      if (facRes.data.length > 0) {
        const targetId =
          selectedFacilityId && facRes.data.some((f) => f.id === selectedFacilityId)
            ? selectedFacilityId
            : facRes.data[0].id;
        setSelectedFacilityId(targetId);
        setCreatingNew(false);
        populateFacilityForm(facRes.data.find((f) => f.id === targetId) || null);
      } else {
        setCreatingNew(true);
        populateFacilityForm(null);
      }
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to load facility workspace.');
    } finally {
      setLoading(false);
    }
  };

  const loadSelectedFacilityDetails = async (facilityId: string) => {
    if (!facilityId) return;
    try {
      const [provRes, schedRes, apptRes] = await Promise.all([
        apiClient<ApiResponse<FacilityProvider[]>>(`/facilities/${facilityId}/providers`),
        apiClient<ApiResponse<ProviderSchedule[]>>(`/availability/schedules/facilities/${facilityId}`),
        apiClient<ApiResponse<Page<Appointment>>>(`/appointments/facility/${facilityId}?page=0&size=50`),
      ]);
      setFacilityProviders(provRes.data);
      setSchedules(schedRes.data);
      setAppointments(apptRes.data.content);
      if (provRes.data.length > 0) {
        setSchedProviderId((prev) => prev || provRes.data[0].providerId);
      }
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to load facility operational data.');
    }
  };

  useEffect(() => {
    void loadFacilitiesAndDirectory();
  }, []);

  useEffect(() => {
    if (selectedFacilityId && !creatingNew) {
      const fac = facilities.find((f) => f.id === selectedFacilityId) || null;
      populateFacilityForm(fac);
      void loadSelectedFacilityDetails(selectedFacilityId);
    }
  }, [selectedFacilityId, creatingNew]);

  const handleSaveFacility = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);

    try {
      const payload = {
        name: facName.trim(),
        facilityType: facType,
        addressLine: addressLine.trim(),
        city: city.trim(),
        state: stateName.trim(),
        postalCode: postalCode.trim() || null,
        phone: phone.trim() || null,
        email: email.trim() || null,
        operatingHours: operatingHours.trim() || null,
        accessibilityInfo: accessibilityInfo.trim() || null,
      };

      if (creatingNew || !selectedFacilityId) {
        const res = await apiClient<ApiResponse<HealthcareFacility>>('/facilities', {
          method: 'POST',
          body: JSON.stringify(payload),
        });
        setSuccessMsg('Facility registered with PENDING verification status.');
        setCreatingNew(false);
        setSelectedFacilityId(res.data.id);
      } else {
        await apiClient<ApiResponse<HealthcareFacility>>(`/facilities/${selectedFacilityId}`, {
          method: 'PUT',
          body: JSON.stringify(payload),
        });
        setSuccessMsg('Facility profile and operating information updated.');
      }
      await loadFacilitiesAndDirectory();
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to save facility.');
    } finally {
      setSaving(false);
    }
  };

  const handleAssociateProvider = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFacilityId || !assocProviderId) return;
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient(`/facilities/${selectedFacilityId}/providers`, {
        method: 'POST',
        body: JSON.stringify({
          providerId: assocProviderId,
          relationshipType: assocRole.trim(),
          consultationFee: assocFee ? Number(assocFee) : null,
          currency: 'INR',
          active: true,
        }),
      });
      setSuccessMsg('Provider associated with facility.');
      await loadSelectedFacilityDetails(selectedFacilityId);
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to associate provider.');
    } finally {
      setSaving(false);
    }
  };

  const handleRemoveProvider = async (providerId: string) => {
    if (!selectedFacilityId) return;
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient(`/facilities/${selectedFacilityId}/providers/${providerId}`, {
        method: 'DELETE',
      });
      setSuccessMsg('Provider association removed.');
      await loadSelectedFacilityDetails(selectedFacilityId);
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to remove provider association.');
    }
  };

  const handleCreateSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFacilityId || !schedProviderId) return;
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient(`/availability/schedules/facilities/${selectedFacilityId}/providers/${schedProviderId}`, {
        method: 'POST',
        body: JSON.stringify({
          facilityId: selectedFacilityId,
          dayOfWeek: schedDay,
          startTime: schedStart,
          endTime: schedEnd,
          slotDurationMinutes: schedDuration,
          active: true,
        }),
      });
      setSuccessMsg(`Schedule added for ${schedDay}.`);
      await loadSelectedFacilityDetails(selectedFacilityId);
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to create facility schedule.');
    } finally {
      setSaving(false);
    }
  };

  const handleUpdateAppointmentStatus = async (appointmentId: string, status: AppointmentStatus) => {
    if (!selectedFacilityId) return;
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient(`/appointments/${appointmentId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({
          status,
          reason: `Updated to ${status} by facility administrator`,
        }),
      });
      setSuccessMsg(`Appointment updated to ${status}.`);
      await loadSelectedFacilityDetails(selectedFacilityId);
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to update appointment.');
    }
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem 0' }}>
        <LoadingSpinner message="Loading Facility Administration Portal..." />
      </div>
    );
  }

  const tabButtonStyle = (tab: FacilityTab) => ({
    padding: '0.6rem 1.1rem',
    borderRadius: 'var(--radius-md)',
    border: activeTab === tab ? '1px solid var(--color-secondary)' : '1px solid var(--color-border)',
    backgroundColor: activeTab === tab ? 'var(--color-secondary)' : 'var(--color-bg-card)',
    color: activeTab === tab ? '#ffffff' : 'var(--color-text-main)',
    fontWeight: 600,
    fontSize: '0.9rem',
    cursor: 'pointer',
  });

  return (
    <div style={{ maxWidth: '1150px', margin: '2rem auto', padding: '0 1rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.85rem', fontWeight: 700, margin: '0 0 0.25rem 0' }}>
            Facility Administration Portal
          </h1>
          <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>
            Administer permitted clinics and hospitals, provider associations, schedules, and appointments.
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
          {facilities.length > 0 && (
            <select
              value={creatingNew ? '' : selectedFacilityId}
              onChange={(e) => {
                setCreatingNew(false);
                setSelectedFacilityId(e.target.value);
              }}
              style={{ padding: '0.55rem 0.75rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff', fontWeight: 600 }}
            >
              {facilities.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.name} ({f.city})
                </option>
              ))}
            </select>
          )}
          <button
            type="button"
            onClick={() => {
              setCreatingNew(true);
              setActiveTab('profile');
              populateFacilityForm(null);
            }}
            style={{
              padding: '0.55rem 1rem',
              borderRadius: 'var(--radius-md)',
              border: '1px solid var(--color-secondary)',
              backgroundColor: '#fff',
              color: 'var(--color-secondary)',
              fontWeight: 600,
              cursor: 'pointer',
            }}
          >
            + Register Facility
          </button>
        </div>
      </div>

      {errorMsg && <AlertBanner type="danger" message={errorMsg} onClose={() => setErrorMsg(null)} />}
      {successMsg && <AlertBanner type="success" message={successMsg} onClose={() => setSuccessMsg(null)} />}

      {/* Tabs */}
      <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', marginBottom: '1.75rem' }}>
        <button type="button" style={tabButtonStyle('overview')} onClick={() => setActiveTab('overview')} disabled={!selectedFacility}>
          Overview
        </button>
        <button type="button" style={tabButtonStyle('profile')} onClick={() => setActiveTab('profile')}>
          Facility Profile & Hours
        </button>
        <button type="button" style={tabButtonStyle('providers')} onClick={() => setActiveTab('providers')} disabled={!selectedFacility || creatingNew}>
          Associated Providers ({facilityProviders.length})
        </button>
        <button type="button" style={tabButtonStyle('schedules')} onClick={() => setActiveTab('schedules')} disabled={!selectedFacility || creatingNew}>
          Schedule Administration ({schedules.length})
        </button>
        <button type="button" style={tabButtonStyle('appointments')} onClick={() => setActiveTab('appointments')} disabled={!selectedFacility || creatingNew}>
          Appointments ({appointments.length})
        </button>
      </div>

      {/* OVERVIEW */}
      {activeTab === 'overview' && selectedFacility && (
        <div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1.25rem', marginBottom: '2rem' }}>
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>VERIFICATION STATUS</div>
              <div style={{ marginTop: '0.5rem' }}>
                <VerificationPill status={selectedFacility.verificationStatus} />
              </div>
              <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)', marginTop: '0.5rem' }}>
                Verified by Platform Administrators
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>ASSOCIATED PROVIDERS</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, marginTop: '0.35rem' }}>{facilityProviders.length}</div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>ACTIVE SCHEDULES</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, marginTop: '0.35rem' }}>{schedules.length}</div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>FACILITY APPOINTMENTS</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-primary)', marginTop: '0.35rem' }}>{appointments.length}</div>
            </div>
          </div>

          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.75rem' }}>{selectedFacility.name}</h2>
            <p style={{ margin: '0 0 0.5rem 0', color: 'var(--color-text-muted)' }}>
              {selectedFacility.addressLine}, {selectedFacility.city}, {selectedFacility.state} {selectedFacility.postalCode || ''}
            </p>
            <p style={{ margin: '0 0 0.5rem 0', fontSize: '0.9rem' }}>
              <strong>Operating Hours:</strong> {selectedFacility.operatingHours || 'Not specified'}
            </p>
            <p style={{ margin: 0, fontSize: '0.9rem' }}>
              <strong>Accessibility:</strong> {selectedFacility.accessibilityInfo || 'Not specified'}
            </p>
          </div>
        </div>
      )}

      {/* FACILITY PROFILE */}
      {activeTab === 'profile' && (
        <form
          onSubmit={handleSaveFacility}
          style={{ backgroundColor: 'var(--color-bg-card)', padding: '2rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}
        >
          <h2 style={{ fontSize: '1.25rem', fontWeight: 700, marginBottom: '1.25rem' }}>
            {creatingNew ? 'Register New Healthcare Facility' : 'Edit Facility Profile & Operating Information'}
          </h2>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1rem', marginBottom: '1.25rem' }}>
            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Facility Name *</label>
              <input type="text" value={facName} onChange={(e) => setFacName(e.target.value)} required style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Facility Type *</label>
              <select value={facType} onChange={(e) => setFacType(e.target.value as FacilityType)} style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff', boxSizing: 'border-box' }}>
                {FACILITY_TYPES.map((t) => (
                  <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>
                ))}
              </select>
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Address Line *</label>
              <input type="text" value={addressLine} onChange={(e) => setAddressLine(e.target.value)} required style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>City *</label>
              <input type="text" value={city} onChange={(e) => setCity(e.target.value)} required style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>State *</label>
              <input type="text" value={stateName} onChange={(e) => setStateName(e.target.value)} required style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Postal Code</label>
              <input type="text" value={postalCode} onChange={(e) => setPostalCode(e.target.value)} style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Phone</label>
              <input type="text" value={phone} onChange={(e) => setPhone(e.target.value)} style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Contact Email</label>
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Operating Hours</label>
              <input type="text" placeholder="e.g. Mon-Sat 8AM-8PM" value={operatingHours} onChange={(e) => setOperatingHours(e.target.value)} style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
            </div>
          </div>

          <div style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Accessibility Information</label>
            <textarea rows={2} value={accessibilityInfo} onChange={(e) => setAccessibilityInfo(e.target.value)} placeholder="e.g. Wheelchair ramp, ground floor OPD" style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }} />
          </div>

          <button type="submit" disabled={saving} style={{ backgroundColor: 'var(--color-secondary)', color: '#fff', padding: '0.75rem 1.75rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 700, cursor: 'pointer' }}>
            {saving ? 'Saving...' : creatingNew ? 'Register Facility' : 'Update Facility'}
          </button>
        </form>
      )}

      {/* ASSOCIATED PROVIDERS */}
      {activeTab === 'providers' && selectedFacility && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '1.5rem' }}>
          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Associate Provider</h2>
            <form onSubmit={handleAssociateProvider} style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              <select
                value={assocProviderId}
                onChange={(e) => setAssocProviderId(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}
              >
                <option value="">Select Provider</option>
                {directoryProviders.map((p) => (
                  <option key={p.providerId} value={p.providerId}>
                    {p.professionalName} ({p.professionalTitle}) - {p.verificationStatus}
                  </option>
                ))}
              </select>

              <input
                type="text"
                placeholder="Relationship Type (e.g. CONSULTANT, VISITING)"
                value={assocRole}
                onChange={(e) => setAssocRole(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />

              <input
                type="number"
                placeholder="Consultation Fee (INR)"
                value={assocFee}
                onChange={(e) => setAssocFee(e.target.value)}
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />

              <button type="submit" disabled={saving} style={{ backgroundColor: 'var(--color-secondary)', color: '#fff', padding: '0.65rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 600, cursor: 'pointer' }}>
                Add Provider to Facility
              </button>
            </form>
          </div>

          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Associated Providers</h2>
            {facilityProviders.length === 0 ? (
              <p style={{ color: 'var(--color-text-muted)' }}>No providers associated with this facility yet.</p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                {facilityProviders.map((fp) => (
                  <div key={fp.associationId} style={{ padding: '0.85rem', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--color-bg-main)', border: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.75rem' }}>
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                        <strong>{fp.professionalName}</strong>
                        <VerificationPill status={fp.verificationStatus} />
                      </div>
                      <div style={{ fontSize: '0.825rem', color: 'var(--color-text-muted)' }}>
                        {fp.professionalTitle} &bull; {fp.relationshipType} &bull; {fp.currency || 'INR'} {fp.consultationFee ?? 'N/A'}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => handleRemoveProvider(fp.providerId)}
                      style={{ padding: '0.35rem 0.7rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-danger)', color: 'var(--color-danger)', background: '#fff', fontWeight: 600, cursor: 'pointer' }}
                    >
                      Remove
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* SCHEDULE ADMINISTRATION */}
      {activeTab === 'schedules' && selectedFacility && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '1.5rem' }}>
          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Assign Provider Schedule</h2>
            <form onSubmit={handleCreateSchedule} style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              <select
                value={schedProviderId}
                onChange={(e) => setSchedProviderId(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}
              >
                <option value="">Select Associated Provider</option>
                {facilityProviders.map((fp) => (
                  <option key={fp.providerId} value={fp.providerId}>
                    {fp.professionalName}
                  </option>
                ))}
              </select>

              <select value={schedDay} onChange={(e) => setSchedDay(e.target.value)} style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}>
                {DAYS_OF_WEEK.map((d) => (
                  <option key={d} value={d}>{d}</option>
                ))}
              </select>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
                <input type="time" value={schedStart} onChange={(e) => setSchedStart(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                <input type="time" value={schedEnd} onChange={(e) => setSchedEnd(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
              </div>

              <input type="number" min={10} max={120} value={schedDuration} onChange={(e) => setSchedDuration(Number(e.target.value))} style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />

              <button type="submit" disabled={saving || facilityProviders.length === 0} style={{ backgroundColor: 'var(--color-secondary)', color: '#fff', padding: '0.65rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 600, cursor: 'pointer' }}>
                Create Facility Schedule
              </button>
            </form>
          </div>

          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Facility Schedules</h2>
            {schedules.length === 0 ? (
              <p style={{ color: 'var(--color-text-muted)' }}>No schedules configured for this facility.</p>
            ) : (
              <ul style={{ margin: 0, paddingLeft: '1.25rem', fontSize: '0.875rem', lineHeight: '1.7' }}>
                {schedules.map((s) => (
                  <li key={s.id}>
                    <strong>{s.providerName}</strong> &mdash; {s.dayOfWeek}: {s.startTime} - {s.endTime} ({s.slotDurationMinutes}m)
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      )}

      {/* APPOINTMENTS OVERVIEW */}
      {activeTab === 'appointments' && selectedFacility && (
        <div>
          {appointments.length === 0 ? (
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '2rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)', textAlign: 'center', color: 'var(--color-text-muted)' }}>
              No appointments recorded at this facility yet.
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              {appointments.map((a) => (
                <div key={a.id} style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem 1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem', alignItems: 'center' }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.35rem' }}>
                      <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)' }}>{a.bookingReference}</span>
                      <AppointmentStatusBadge status={a.status} />
                    </div>
                    <div style={{ fontWeight: 700 }}>{a.patientName} &rarr; {a.providerName}</div>
                    <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                      {new Date(a.scheduledStart).toLocaleString('en-IN')}
                    </div>
                  </div>

                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    {(a.status === 'CONFIRMED' || a.status === 'PENDING') && (
                      <>
                        <button type="button" onClick={() => handleUpdateAppointmentStatus(a.id, 'COMPLETED')} style={{ padding: '0.45rem 0.8rem', borderRadius: 'var(--radius-sm)', border: 'none', backgroundColor: 'var(--color-primary)', color: '#fff', fontWeight: 600, cursor: 'pointer' }}>
                          Complete
                        </button>
                        <button type="button" onClick={() => handleUpdateAppointmentStatus(a.id, 'CANCELLED')} style={{ padding: '0.45rem 0.8rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-danger)', backgroundColor: '#fff', color: 'var(--color-danger)', fontWeight: 600, cursor: 'pointer' }}>
                          Cancel
                        </button>
                      </>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
