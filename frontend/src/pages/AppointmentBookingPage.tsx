import React, { useEffect, useState } from 'react';
import { useParams, useSearchParams, useNavigate, Link } from 'react-router-dom';
import type { ProviderProfile, AppointmentSlot, ApiResponse } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { useAuth } from '../context/AuthContext';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { VerificationPill } from '../components/common/VerificationPill';

export const AppointmentBookingPage: React.FC = () => {
  const { providerId } = useParams<{ providerId: string }>();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();

  const [provider, setProvider] = useState<ProviderProfile | null>(null);
  const [selectedFacilityId, setSelectedFacilityId] = useState<string>(searchParams.get('facilityId') || '');
  const [todayStr] = useState<string>(() => new Date().toISOString().split('T')[0]);
  const [selectedDate, setSelectedDate] = useState<string>(() => new Date().toISOString().split('T')[0]);

  const [slots, setSlots] = useState<AppointmentSlot[]>([]);
  const [selectedSlot, setSelectedSlot] = useState<AppointmentSlot | null>(null);
  const [reasonForVisit, setReasonForVisit] = useState('');

  const [loadingProvider, setLoadingProvider] = useState(true);
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  // Load provider details
  useEffect(() => {
    async function loadProvider() {
      if (!providerId) return;
      try {
        setLoadingProvider(true);
        const res = await apiClient<ApiResponse<ProviderProfile>>(`/providers/${providerId}`);
        setProvider(res.data);

        // Preselect facility if not specified
        setSelectedFacilityId((prev) =>
          !prev && res.data.facilityAssociations.length > 0
            ? res.data.facilityAssociations[0].facilityId
            : prev
        );
      } catch (err) {
        if (err instanceof ApiError) {
          setErrorMsg(err.message);
        } else {
          setErrorMsg('Failed to load provider details.');
        }
      } finally {
        setLoadingProvider(false);
      }
    }
    loadProvider();
  }, [providerId]);

  // Load slots when provider, facility, or date change
  useEffect(() => {
    async function fetchSlots() {
      if (!providerId || !selectedFacilityId || !selectedDate) {
        setSlots([]);
        return;
      }

      setLoadingSlots(true);
      setErrorMsg(null);
      setSelectedSlot(null);

      try {
        const res = await apiClient<ApiResponse<AppointmentSlot[]>>(
          `/availability/slots?providerId=${providerId}&facilityId=${selectedFacilityId}&date=${selectedDate}`
        );
        setSlots(res.data);
      } catch (err) {
        if (err instanceof ApiError) {
          setErrorMsg(err.message);
        } else {
          setErrorMsg('Failed to load available appointment slots.');
        }
      } finally {
        setLoadingSlots(false);
      }
    }
    fetchSlots();
  }, [providerId, selectedFacilityId, selectedDate]);

  const handleBooking = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!isAuthenticated) {
      navigate('/login', { state: { from: { pathname: `/booking/${providerId}` } } });
      return;
    }

    if (!selectedSlot) {
      setErrorMsg('Please select an appointment time slot.');
      return;
    }

    setSubmitting(true);
    setErrorMsg(null);

    try {
      await apiClient('/appointments', {
        method: 'POST',
        body: JSON.stringify({
          slotId: selectedSlot.id,
          reasonForVisit,
        }),
      });

      setSuccessMsg('Appointment booked successfully! Redirecting to your appointments...');
      setTimeout(() => {
        navigate('/appointments');
      }, 1500);
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorMsg(err.message || 'Could not complete booking. The slot may have been taken.');
      } else {
        setErrorMsg('Network error. Please try again.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loadingProvider) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem 0' }}>
        <LoadingSpinner message="Loading appointment booking system..." />
      </div>
    );
  }

  if (!provider) {
    return (
      <div style={{ maxWidth: '800px', margin: '2rem auto', padding: '0 1rem' }}>
        <AlertBanner type="danger" message={errorMsg || 'Provider profile not found.'} />
        <Link to="/providers" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>
          &larr; Back to Provider Search
        </Link>
      </div>
    );
  }

  return (
    <div style={{ maxWidth: '900px', margin: '2rem auto', padding: '0 1rem' }}>
      <Link
        to={`/providers/${provider.id}`}
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: '0.4rem',
          color: 'var(--color-text-muted)',
          textDecoration: 'none',
          fontSize: '0.875rem',
          marginBottom: '1.25rem',
        }}
      >
        &larr; Back to {provider.professionalName}'s Profile
      </Link>

      <div
        style={{
          backgroundColor: 'var(--color-bg-card)',
          borderRadius: 'var(--radius-lg)',
          padding: '2rem',
          border: '1px solid var(--color-border)',
          boxShadow: 'var(--shadow-sm)',
        }}
      >
        <div style={{ borderBottom: '1px solid var(--color-border)', paddingBottom: '1.25rem', marginBottom: '1.5rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.25rem' }}>
            <h1 style={{ fontSize: '1.5rem', fontWeight: 700, margin: 0 }}>
              Book Appointment with {provider.professionalName}
            </h1>
            <VerificationPill status={provider.verificationStatus} />
          </div>
          <div style={{ color: 'var(--color-primary)', fontWeight: 600, fontSize: '0.95rem' }}>
            {provider.professionalTitle}
          </div>
        </div>

        {!isAuthenticated && (
          <AlertBanner
            type="info"
            message="You can check live slot availability below. You will be asked to sign in before confirming your appointment."
          />
        )}
        {provider.verificationStatus !== 'VERIFIED' && (
          <AlertBanner
            type="warning"
            message="This provider's credentials are not yet verified. Appointments cannot be booked until verification is complete."
          />
        )}
        {errorMsg && <AlertBanner type="danger" message={errorMsg} onClose={() => setErrorMsg(null)} />}
        {successMsg && <AlertBanner type="success" message={successMsg} />}

        <form onSubmit={handleBooking}>
          {/* Step 1: Select Facility */}
          <div style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.9rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              1. Select Healthcare Facility / Clinic
            </label>
            {provider.facilityAssociations.length > 0 ? (
              <select
                value={selectedFacilityId}
                onChange={(e) => setSelectedFacilityId(e.target.value)}
                style={{
                  width: '100%',
                  maxWidth: '500px',
                  padding: '0.65rem 0.85rem',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid var(--color-border)',
                  fontSize: '0.95rem',
                  backgroundColor: '#fff',
                }}
              >
                {provider.facilityAssociations.map((f) => (
                  <option key={f.facilityId} value={f.facilityId}>
                    {f.facilityName} ({f.currency || 'INR'} {f.consultationFee ?? 'N/A'})
                  </option>
                ))}
              </select>
            ) : (
              <p style={{ color: 'var(--color-danger)', fontSize: '0.875rem' }}>
                This provider is currently not affiliated with any facility.
              </p>
            )}
          </div>

          {/* Step 2: Select Date */}
          <div style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.9rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              2. Select Consultation Date
            </label>
            <input
              type="date"
              value={selectedDate}
              min={todayStr}
              onChange={(e) => setSelectedDate(e.target.value)}
              style={{
                padding: '0.65rem 0.85rem',
                borderRadius: 'var(--radius-md)',
                border: '1px solid var(--color-border)',
                fontSize: '0.95rem',
              }}
            />
          </div>

          {/* Step 3: Choose Available Slot */}
          <div style={{ marginBottom: '2rem' }}>
            <label style={{ display: 'block', fontSize: '0.9rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              3. Select Available Slot
            </label>

            {loadingSlots ? (
              <div style={{ padding: '1rem 0' }}>
                <LoadingSpinner message="Checking available doctor slots..." />
              </div>
            ) : slots.length === 0 ? (
              <div
                style={{
                  padding: '1.5rem',
                  backgroundColor: 'var(--color-bg-main)',
                  borderRadius: 'var(--radius-md)',
                  color: 'var(--color-text-muted)',
                  fontSize: '0.9rem',
                }}
              >
                No slots are available for {provider.professionalName} on {selectedDate}.
                The doctor may not be scheduled, has blocked this date, or all slots are booked.
              </div>
            ) : (
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(130px, 1fr))', gap: '0.75rem' }}>
                {slots.map((s) => {
                  const isSelected = selectedSlot?.id === s.id;
                  return (
                    <button
                      key={s.id}
                      type="button"
                      onClick={() => setSelectedSlot(s)}
                      style={{
                        padding: '0.75rem 0.5rem',
                        borderRadius: 'var(--radius-md)',
                        border: isSelected ? '2px solid var(--color-primary)' : '1px solid var(--color-border)',
                        backgroundColor: isSelected ? 'var(--color-primary-light)' : '#ffffff',
                        color: isSelected ? 'var(--color-primary-hover)' : 'var(--color-text-main)',
                        fontWeight: isSelected ? 700 : 500,
                        fontSize: '0.9rem',
                        cursor: 'pointer',
                        textAlign: 'center',
                      }}
                    >
                      {s.startTime.substring(0, 5)} - {s.endTime.substring(0, 5)}
                    </button>
                  );
                })}
              </div>
            )}
          </div>

          {/* Step 4: Reason for Visit */}
          <div style={{ marginBottom: '2rem' }}>
            <label style={{ display: 'block', fontSize: '0.9rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              4. Reason for Consultation (Optional)
            </label>
            <textarea
              value={reasonForVisit}
              onChange={(e) => setReasonForVisit(e.target.value)}
              placeholder="Briefly state symptoms or clinical concern for the doctor's preparation..."
              rows={3}
              style={{
                width: '100%',
                padding: '0.65rem 0.85rem',
                borderRadius: 'var(--radius-md)',
                border: '1px solid var(--color-border)',
                fontSize: '0.95rem',
                boxSizing: 'border-box',
              }}
            />
          </div>

          {/* Submit */}
          <div>
            <button
              type="submit"
              disabled={submitting || !selectedSlot}
              style={{
                backgroundColor: 'var(--color-primary)',
                color: '#ffffff',
                padding: '0.85rem 2rem',
                border: 'none',
                borderRadius: 'var(--radius-md)',
                fontWeight: 700,
                fontSize: '1rem',
                cursor: submitting || !selectedSlot ? 'not-allowed' : 'pointer',
                opacity: submitting || !selectedSlot ? 0.6 : 1,
              }}
            >
              {submitting ? 'Confirming with Backend...' : 'Confirm Appointment'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
