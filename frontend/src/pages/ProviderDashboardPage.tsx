import React, { useEffect, useState } from 'react';
import type {
  ApiResponse,
  Appointment,
  AppointmentStatus,
  HealthcareFacility,
  Page,
  ProviderBlockedDate,
  ProviderProfile,
  ProviderSchedule,
  Qualification,
  Specialty,
} from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';
import { AppointmentStatusBadge } from '../components/common/AppointmentStatusBadge';

type ProviderTab = 'overview' | 'profile' | 'availability' | 'appointments';

const DAYS_OF_WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

export const ProviderDashboardPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<ProviderTab>('overview');
  const [profile, setProfile] = useState<ProviderProfile | null>(null);
  const [profileMissing, setProfileMissing] = useState(false);

  const [specialties, setSpecialties] = useState<Specialty[]>([]);
  const [facilities, setFacilities] = useState<HealthcareFacility[]>([]);
  const [schedules, setSchedules] = useState<ProviderSchedule[]>([]);
  const [blockedDates, setBlockedDates] = useState<ProviderBlockedDate[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  // Profile form state
  const [profName, setProfName] = useState('');
  const [profTitle, setProfTitle] = useState('');
  const [yearsExp, setYearsExp] = useState<number>(0);
  const [bio, setBio] = useState('');
  const [languages, setLanguages] = useState('');
  const [selectedSpecialtyIds, setSelectedSpecialtyIds] = useState<string[]>([]);
  const [qualifications, setQualifications] = useState<Qualification[]>([]);
  const [regNumber, setRegNumber] = useState('');
  const [medicalCouncil, setMedicalCouncil] = useState('');
  const [regYear, setRegYear] = useState<string>('');

  // Schedule form state
  const [schedFacilityId, setSchedFacilityId] = useState('');
  const [schedDay, setSchedDay] = useState('MONDAY');
  const [schedStart, setSchedStart] = useState('09:00');
  const [schedEnd, setSchedEnd] = useState('13:00');
  const [schedDuration, setSchedDuration] = useState(30);

  // Specific date availability form
  const [dateFacilityId, setDateFacilityId] = useState('');
  const [availDate, setAvailDate] = useState('');
  const [dateStart, setDateStart] = useState('10:00');
  const [dateEnd, setDateEnd] = useState('14:00');

  // Blocked date form
  const [blockDate, setBlockDate] = useState('');
  const [blockReason, setBlockReason] = useState('');

  // Appointment filter & action
  const [apptFilter, setApptFilter] = useState<'ALL' | 'PENDING' | 'CONFIRMED' | 'HISTORY'>('ALL');
  const [actionNote, setActionNote] = useState('');

  const loadAll = async () => {
    setLoading(true);
    setErrorMsg(null);
    try {
      const [specRes, facRes] = await Promise.all([
        apiClient<ApiResponse<Specialty[]>>('/specialties'),
        apiClient<ApiResponse<Page<HealthcareFacility>>>('/facilities?page=0&size=50'),
      ]);
      setSpecialties(specRes.data);
      setFacilities(facRes.data.content);
      if (facRes.data.content.length > 0) {
        setSchedFacilityId((prev) => prev || facRes.data.content[0].id);
        setDateFacilityId((prev) => prev || facRes.data.content[0].id);
      }

      try {
        const profRes = await apiClient<ApiResponse<ProviderProfile>>('/providers/me');
        const p = profRes.data;
        setProfile(p);
        setProfileMissing(false);
        setProfName(p.professionalName);
        setProfTitle(p.professionalTitle);
        setYearsExp(p.yearsOfExperience ?? 0);
        setBio(p.biography || '');
        setLanguages(p.languagesSpoken || '');
        setSelectedSpecialtyIds(p.specialties.map((s) => s.id));
        setQualifications(p.qualifications || []);
        setRegNumber(p.registration?.registrationNumber || '');
        setMedicalCouncil(p.registration?.medicalCouncil || '');
        setRegYear(p.registration?.registrationYear ? String(p.registration.registrationYear) : '');

        const [schedRes, blockRes, apptRes] = await Promise.all([
          apiClient<ApiResponse<ProviderSchedule[]>>(`/availability/schedules/providers/${p.id}`),
          apiClient<ApiResponse<ProviderBlockedDate[]>>(`/availability/blocked-dates/providers/${p.id}`),
          apiClient<ApiResponse<Page<Appointment>>>('/appointments/me?page=0&size=50'),
        ]);
        setSchedules(schedRes.data);
        setBlockedDates(blockRes.data);
        setAppointments(apptRes.data.content);
      } catch (err) {
        if (err instanceof ApiError && err.status === 404) {
          setProfileMissing(true);
          setProfile(null);
        } else {
          throw err;
        }
      }
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to load provider workspace.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadAll();
  }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);

    try {
      const payload = {
        professionalName: profName.trim(),
        professionalTitle: profTitle.trim(),
        yearsOfExperience: yearsExp,
        biography: bio.trim() || null,
        languagesSpoken: languages.trim() || null,
        specialtyIds: selectedSpecialtyIds,
        qualifications: qualifications.filter((q) => q.degree.trim() && q.institution.trim()),
        registration:
          regNumber.trim() && medicalCouncil.trim()
            ? {
                registrationNumber: regNumber.trim(),
                medicalCouncil: medicalCouncil.trim(),
                registrationYear: regYear ? Number(regYear) : null,
              }
            : null,
        facilityAssociations: profile?.facilityAssociations || [],
      };

      const method = profileMissing ? 'POST' : 'PUT';
      const res = await apiClient<ApiResponse<ProviderProfile>>('/providers/me', {
        method,
        body: JSON.stringify(payload),
      });
      setProfile(res.data);
      setProfileMissing(false);
      setSuccessMsg('Provider profile saved. Verification decisions remain managed by Platform Administrators.');
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to save provider profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleAddQualification = () => {
    setQualifications([...qualifications, { degree: '', institution: '', completionYear: undefined }]);
  };

  const handleUpdateQualification = (idx: number, field: keyof Qualification, value: string) => {
    const updated = [...qualifications];
    if (field === 'completionYear') {
      updated[idx] = { ...updated[idx], completionYear: value ? Number(value) : undefined };
    } else {
      updated[idx] = { ...updated[idx], [field]: value };
    }
    setQualifications(updated);
  };

  const handleToggleSpecialty = (id: string) => {
    setSelectedSpecialtyIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const handleCreateSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!schedFacilityId) {
      setErrorMsg('Please select a facility for the schedule.');
      return;
    }
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient('/availability/schedules', {
        method: 'POST',
        body: JSON.stringify({
          facilityId: schedFacilityId,
          dayOfWeek: schedDay,
          startTime: schedStart,
          endTime: schedEnd,
          slotDurationMinutes: schedDuration,
          active: true,
        }),
      });
      setSuccessMsg(`Weekly schedule added for ${schedDay}.`);
      await loadAll();
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to create weekly schedule.');
    } finally {
      setSaving(false);
    }
  };

  const handleAddDateAvailability = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!dateFacilityId || !availDate) return;
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient('/availability/dates', {
        method: 'POST',
        body: JSON.stringify({
          facilityId: dateFacilityId,
          availableDate: availDate,
          startTime: dateStart,
          endTime: dateEnd,
          slotDurationMinutes: 30,
          active: true,
        }),
      });
      setSuccessMsg(`Specific date availability added for ${availDate}.`);
      setAvailDate('');
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to add specific date availability.');
    } finally {
      setSaving(false);
    }
  };

  const handleAddBlockedDate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!blockDate) return;
    setSaving(true);
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient('/availability/blocked-dates', {
        method: 'POST',
        body: JSON.stringify({
          blockedDate: blockDate,
          reason: blockReason.trim() || 'Provider unavailability',
        }),
      });
      setSuccessMsg(`Blocked date recorded for ${blockDate}.`);
      setBlockDate('');
      setBlockReason('');
      await loadAll();
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to record blocked date.');
    } finally {
      setSaving(false);
    }
  };

  const handleUpdateAppointmentStatus = async (appointmentId: string, status: AppointmentStatus) => {
    setErrorMsg(null);
    setSuccessMsg(null);
    try {
      await apiClient(`/appointments/${appointmentId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({
          status,
          reason: actionNote.trim() || `Updated to ${status} by provider`,
        }),
      });
      setActionNote('');
      setSuccessMsg(`Appointment status updated to ${status}.`);
      await loadAll();
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? err.message : 'Failed to update appointment status.');
    }
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem 0' }}>
        <LoadingSpinner message="Loading Provider Portal..." />
      </div>
    );
  }

  const pendingAppointments = appointments.filter((a) => a.status === 'PENDING');
  const confirmedAppointments = appointments.filter((a) => a.status === 'CONFIRMED');
  const filteredAppointments = appointments.filter((a) => {
    if (apptFilter === 'PENDING') return a.status === 'PENDING';
    if (apptFilter === 'CONFIRMED') return a.status === 'CONFIRMED';
    if (apptFilter === 'HISTORY') {
      return a.status === 'COMPLETED' || a.status === 'CANCELLED' || a.status === 'REJECTED' || a.status === 'NO_SHOW';
    }
    return true;
  });

  const tabButtonStyle = (tab: ProviderTab) => ({
    padding: '0.6rem 1.1rem',
    borderRadius: 'var(--radius-md)',
    border: activeTab === tab ? '1px solid var(--color-primary)' : '1px solid var(--color-border)',
    backgroundColor: activeTab === tab ? 'var(--color-primary)' : 'var(--color-bg-card)',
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
            Healthcare Provider Portal
          </h1>
          <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>
            Manage your clinical profile, schedules, blocked dates, and patient appointments.
          </p>
        </div>
        {profile && <VerificationPill status={profile.verificationStatus} />}
      </div>

      {errorMsg && <AlertBanner type="danger" message={errorMsg} onClose={() => setErrorMsg(null)} />}
      {successMsg && <AlertBanner type="success" message={successMsg} onClose={() => setSuccessMsg(null)} />}

      {profileMissing && (
        <AlertBanner
          type="info"
          title="Complete Your Provider Profile"
          message="You have not created your provider profile yet. Complete the form below so administrators can review and verify your credentials."
        />
      )}

      {/* Navigation Tabs */}
      <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', marginBottom: '1.75rem' }}>
        <button type="button" style={tabButtonStyle('overview')} onClick={() => setActiveTab('overview')}>
          Overview
        </button>
        <button type="button" style={tabButtonStyle('profile')} onClick={() => setActiveTab('profile')}>
          Profile & Qualifications
        </button>
        <button
          type="button"
          style={tabButtonStyle('availability')}
          onClick={() => setActiveTab('availability')}
          disabled={profileMissing}
        >
          Availability & Schedules
        </button>
        <button
          type="button"
          style={tabButtonStyle('appointments')}
          onClick={() => setActiveTab('appointments')}
          disabled={profileMissing}
        >
          Appointments ({appointments.length})
        </button>
      </div>

      {/* OVERVIEW TAB */}
      {activeTab === 'overview' && (
        <div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1.25rem', marginBottom: '2rem' }}>
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>VERIFICATION STATUS</div>
              <div style={{ marginTop: '0.5rem' }}>
                {profile ? <VerificationPill status={profile.verificationStatus} /> : <span>Not Created</span>}
              </div>
              <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)', marginTop: '0.5rem' }}>
                Managed strictly by Platform Administrators
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>ASSOCIATED FACILITIES</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, marginTop: '0.35rem' }}>
                {profile?.facilityAssociations?.length ?? 0}
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>CONFIRMED UPCOMING</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-success)', marginTop: '0.35rem' }}>
                {confirmedAppointments.length}
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>PENDING REQUESTS</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-warning)', marginTop: '0.35rem' }}>
                {pendingAppointments.length}
              </div>
            </div>
          </div>

          {profile && (
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.75rem' }}>Associated Facilities</h2>
              {profile.facilityAssociations.length === 0 ? (
                <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>
                  No facility associations yet. Facility administrators can associate you with their clinic or hospital.
                </p>
              ) : (
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1rem' }}>
                  {profile.facilityAssociations.map((f) => (
                    <div key={f.facilityId} style={{ padding: '1rem', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--color-bg-main)', border: '1px solid var(--color-border)' }}>
                      <div style={{ fontWeight: 700 }}>{f.facilityName}</div>
                      <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>Role: {f.relationshipType}</div>
                      <div style={{ fontSize: '0.85rem', color: 'var(--color-secondary)', fontWeight: 600 }}>
                        Fee: {f.currency || 'INR'} {f.consultationFee ?? 'N/A'}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      )}

      {/* PROFILE & QUALIFICATIONS TAB */}
      {activeTab === 'profile' && (
        <form
          onSubmit={handleSaveProfile}
          style={{ backgroundColor: 'var(--color-bg-card)', padding: '2rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
            <h2 style={{ fontSize: '1.25rem', fontWeight: 700, margin: 0 }}>
              {profileMissing ? 'Create Provider Profile' : 'Update Professional Profile'}
            </h2>
            {profile && (
              <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                Verification: <strong>{profile.verificationStatus}</strong>
                {profile.verificationNotes ? ` — ${profile.verificationNotes}` : ''}
              </div>
            )}
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1rem', marginBottom: '1.25rem' }}>
            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Professional Name *</label>
              <input
                type="text"
                value={profName}
                onChange={(e) => setProfName(e.target.value)}
                required
                style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }}
              />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Professional Title *</label>
              <input
                type="text"
                value={profTitle}
                onChange={(e) => setProfTitle(e.target.value)}
                placeholder="e.g. Consultant Cardiologist"
                required
                style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }}
              />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Years of Experience</label>
              <input
                type="number"
                min={0}
                value={yearsExp}
                onChange={(e) => setYearsExp(Number(e.target.value))}
                style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }}
              />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Languages Spoken</label>
              <input
                type="text"
                value={languages}
                onChange={(e) => setLanguages(e.target.value)}
                placeholder="e.g. English, Hindi"
                style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }}
              />
            </div>
          </div>

          <div style={{ marginBottom: '1.25rem' }}>
            <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>Biography</label>
            <textarea
              rows={3}
              value={bio}
              onChange={(e) => setBio(e.target.value)}
              style={{ width: '100%', padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', boxSizing: 'border-box' }}
            />
          </div>

          <div style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.5rem' }}>Clinical Specialties</label>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
              {specialties.map((s) => {
                const selected = selectedSpecialtyIds.includes(s.id);
                return (
                  <button
                    key={s.id}
                    type="button"
                    onClick={() => handleToggleSpecialty(s.id)}
                    style={{
                      padding: '0.35rem 0.75rem',
                      borderRadius: 'var(--radius-sm)',
                      border: selected ? '1px solid var(--color-primary)' : '1px solid var(--color-border)',
                      backgroundColor: selected ? 'var(--color-primary-light)' : '#fff',
                      color: selected ? 'var(--color-primary-hover)' : 'var(--color-text-muted)',
                      fontWeight: 600,
                      fontSize: '0.825rem',
                      cursor: 'pointer',
                    }}
                  >
                    {s.name}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Medical Registration */}
          <div style={{ borderTop: '1px solid var(--color-border)', paddingTop: '1.25rem', marginBottom: '1.5rem' }}>
            <h3 style={{ fontSize: '1.05rem', fontWeight: 600, marginBottom: '0.75rem' }}>Medical Council Registration</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1rem' }}>
              <input
                type="text"
                placeholder="Registration Number"
                value={regNumber}
                onChange={(e) => setRegNumber(e.target.value)}
                style={{ padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />
              <input
                type="text"
                placeholder="Medical Council"
                value={medicalCouncil}
                onChange={(e) => setMedicalCouncil(e.target.value)}
                style={{ padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />
              <input
                type="number"
                placeholder="Registration Year"
                value={regYear}
                onChange={(e) => setRegYear(e.target.value)}
                style={{ padding: '0.6rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />
            </div>
          </div>

          {/* Qualifications */}
          <div style={{ borderTop: '1px solid var(--color-border)', paddingTop: '1.25rem', marginBottom: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
              <h3 style={{ fontSize: '1.05rem', fontWeight: 600, margin: 0 }}>Academic Qualifications</h3>
              <button
                type="button"
                onClick={handleAddQualification}
                style={{ padding: '0.35rem 0.75rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-primary)', color: 'var(--color-primary)', background: 'none', cursor: 'pointer', fontWeight: 600 }}
              >
                + Add Qualification
              </button>
            </div>
            {qualifications.map((q, idx) => (
              <div key={idx} style={{ display: 'grid', gridTemplateColumns: '2fr 2fr 1fr', gap: '0.75rem', marginBottom: '0.75rem' }}>
                <input
                  type="text"
                  placeholder="Degree (e.g. MBBS, MD)"
                  value={q.degree}
                  onChange={(e) => handleUpdateQualification(idx, 'degree', e.target.value)}
                  style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
                />
                <input
                  type="text"
                  placeholder="Institution"
                  value={q.institution}
                  onChange={(e) => handleUpdateQualification(idx, 'institution', e.target.value)}
                  style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
                />
                <input
                  type="number"
                  placeholder="Year"
                  value={q.completionYear ?? ''}
                  onChange={(e) => handleUpdateQualification(idx, 'completionYear', e.target.value)}
                  style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
                />
              </div>
            ))}
          </div>

          <button
            type="submit"
            disabled={saving}
            style={{
              backgroundColor: 'var(--color-primary)',
              color: '#fff',
              padding: '0.75rem 1.75rem',
              border: 'none',
              borderRadius: 'var(--radius-md)',
              fontWeight: 700,
              cursor: saving ? 'not-allowed' : 'pointer',
            }}
          >
            {saving ? 'Saving...' : profileMissing ? 'Create Profile' : 'Save Changes'}
          </button>
        </form>
      )}

      {/* AVAILABILITY & SCHEDULES TAB */}
      {activeTab === 'availability' && profile && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '1.5rem' }}>
          {/* Recurring Weekly Schedule */}
          <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Add Weekly Schedule</h2>
            <form onSubmit={handleCreateSchedule} style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              <select
                value={schedFacilityId}
                onChange={(e) => setSchedFacilityId(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}
              >
                <option value="">Select Facility</option>
                {facilities.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.name} ({f.city})
                  </option>
                ))}
              </select>

              <select
                value={schedDay}
                onChange={(e) => setSchedDay(e.target.value)}
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}
              >
                {DAYS_OF_WEEK.map((d) => (
                  <option key={d} value={d}>{d}</option>
                ))}
              </select>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
                <input type="time" value={schedStart} onChange={(e) => setSchedStart(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                <input type="time" value={schedEnd} onChange={(e) => setSchedEnd(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
              </div>

              <input
                type="number"
                min={10}
                max={120}
                value={schedDuration}
                onChange={(e) => setSchedDuration(Number(e.target.value))}
                placeholder="Slot Duration (minutes)"
                style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}
              />

              <button type="submit" disabled={saving} style={{ backgroundColor: 'var(--color-primary)', color: '#fff', padding: '0.65rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 600, cursor: 'pointer' }}>
                Save Weekly Rule
              </button>
            </form>

            <h3 style={{ fontSize: '1rem', fontWeight: 600, marginTop: '1.5rem', marginBottom: '0.75rem' }}>Active Weekly Rules</h3>
            {schedules.length === 0 ? (
              <p style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>No weekly schedules configured.</p>
            ) : (
              <ul style={{ margin: 0, paddingLeft: '1.25rem', fontSize: '0.875rem', lineHeight: '1.6' }}>
                {schedules.map((s) => (
                  <li key={s.id}>
                    <strong>{s.dayOfWeek}</strong> at {s.facilityName}: {s.startTime} - {s.endTime} ({s.slotDurationMinutes}m)
                  </li>
                ))}
              </ul>
            )}
          </div>

          {/* Specific Date Availability & Blocked Dates */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Specific Date Availability</h2>
              <form onSubmit={handleAddDateAvailability} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                <select
                  value={dateFacilityId}
                  onChange={(e) => setDateFacilityId(e.target.value)}
                  required
                  style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', backgroundColor: '#fff' }}
                >
                  <option value="">Select Facility</option>
                  {facilities.map((f) => (
                    <option key={f.id} value={f.id}>{f.name}</option>
                  ))}
                </select>
                <input type="date" value={availDate} onChange={(e) => setAvailDate(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
                  <input type="time" value={dateStart} onChange={(e) => setDateStart(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                  <input type="time" value={dateEnd} onChange={(e) => setDateEnd(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                </div>
                <button type="submit" disabled={saving} style={{ backgroundColor: 'var(--color-secondary)', color: '#fff', padding: '0.6rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 600, cursor: 'pointer' }}>
                  Add Date Override
                </button>
              </form>
            </div>

            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '1.5rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)' }}>
              <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>Block Date / Leave</h2>
              <form onSubmit={handleAddBlockedDate} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                <input type="date" value={blockDate} onChange={(e) => setBlockDate(e.target.value)} required style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                <input type="text" placeholder="Reason (e.g. Medical conference)" value={blockReason} onChange={(e) => setBlockReason(e.target.value)} style={{ padding: '0.55rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }} />
                <button type="submit" disabled={saving} style={{ backgroundColor: 'var(--color-danger)', color: '#fff', padding: '0.6rem', border: 'none', borderRadius: 'var(--radius-md)', fontWeight: 600, cursor: 'pointer' }}>
                  Block Date
                </button>
              </form>

              {blockedDates.length > 0 && (
                <ul style={{ marginTop: '1rem', paddingLeft: '1.25rem', fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                  {blockedDates.map((b) => (
                    <li key={b.id}>{b.blockedDate} &mdash; {b.reason || 'Blocked'}</li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </div>
      )}

      {/* APPOINTMENTS TAB */}
      {activeTab === 'appointments' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.25rem' }}>
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
              {(['ALL', 'PENDING', 'CONFIRMED', 'HISTORY'] as const).map((f) => (
                <button
                  key={f}
                  type="button"
                  onClick={() => setApptFilter(f)}
                  style={{
                    padding: '0.4rem 0.85rem',
                    borderRadius: 'var(--radius-sm)',
                    border: '1px solid var(--color-border)',
                    backgroundColor: apptFilter === f ? 'var(--color-primary-light)' : '#fff',
                    fontWeight: apptFilter === f ? 700 : 500,
                    cursor: 'pointer',
                  }}
                >
                  {f}
                </button>
              ))}
            </div>

            <input
              type="text"
              placeholder="Optional note for status updates..."
              value={actionNote}
              onChange={(e) => setActionNote(e.target.value)}
              style={{ padding: '0.45rem 0.75rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)', minWidth: '260px' }}
            />
          </div>

          {filteredAppointments.length === 0 ? (
            <div style={{ backgroundColor: 'var(--color-bg-card)', padding: '2rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--color-border)', textAlign: 'center', color: 'var(--color-text-muted)' }}>
              No appointments match the selected filter.
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              {filteredAppointments.map((a) => (
                <div
                  key={a.id}
                  style={{
                    backgroundColor: 'var(--color-bg-card)',
                    padding: '1.25rem 1.5rem',
                    borderRadius: 'var(--radius-lg)',
                    border: '1px solid var(--color-border)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    flexWrap: 'wrap',
                    gap: '1rem',
                    alignItems: 'center',
                  }}
                >
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.35rem' }}>
                      <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--color-text-muted)' }}>{a.bookingReference}</span>
                      <AppointmentStatusBadge status={a.status} />
                    </div>
                    <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>{a.patientName}</div>
                    <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                      {new Date(a.scheduledStart).toLocaleString('en-IN')} &bull; {a.facilityName}
                    </div>
                    {a.reasonForVisit && (
                      <div style={{ fontSize: '0.85rem', marginTop: '0.3rem' }}>Reason: {a.reasonForVisit}</div>
                    )}
                  </div>

                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                    {a.status === 'PENDING' && (
                      <button
                        type="button"
                        onClick={() => handleUpdateAppointmentStatus(a.id, 'CONFIRMED')}
                        style={{ padding: '0.45rem 0.85rem', borderRadius: 'var(--radius-sm)', border: 'none', backgroundColor: 'var(--color-success)', color: '#fff', fontWeight: 600, cursor: 'pointer' }}
                      >
                        Confirm
                      </button>
                    )}
                    {(a.status === 'CONFIRMED' || a.status === 'PENDING') && (
                      <>
                        <button
                          type="button"
                          onClick={() => handleUpdateAppointmentStatus(a.id, 'COMPLETED')}
                          style={{ padding: '0.45rem 0.85rem', borderRadius: 'var(--radius-sm)', border: 'none', backgroundColor: 'var(--color-primary)', color: '#fff', fontWeight: 600, cursor: 'pointer' }}
                        >
                          Mark Completed
                        </button>
                        <button
                          type="button"
                          onClick={() => handleUpdateAppointmentStatus(a.id, 'NO_SHOW')}
                          style={{ padding: '0.45rem 0.85rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-warning)', backgroundColor: '#fff', color: 'var(--color-warning)', fontWeight: 600, cursor: 'pointer' }}
                        >
                          No Show
                        </button>
                        <button
                          type="button"
                          onClick={() => handleUpdateAppointmentStatus(a.id, 'CANCELLED')}
                          style={{ padding: '0.45rem 0.85rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-danger)', backgroundColor: '#fff', color: 'var(--color-danger)', fontWeight: 600, cursor: 'pointer' }}
                        >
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
