import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import type { Appointment, Page, ApiResponse } from '../types/api';
import { apiClient, ApiError } from '../api/apiClient';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { AlertBanner } from '../components/common/AlertBanner';
import { AppointmentStatusBadge } from '../components/common/AppointmentStatusBadge';

export const MyAppointmentsPage: React.FC = () => {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);

  // Cancellation modal state
  const [cancellingId, setCancellingId] = useState<string | null>(null);
  const [cancelReason, setCancelReason] = useState('');
  const [cancelling, setCancelling] = useState(false);

  const fetchAppointments = async () => {
    try {
      setLoading(true);
      const res = await apiClient<ApiResponse<Page<Appointment>>>('/appointments/me?page=0&size=50');
      setAppointments(res.data.content);
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorMsg(err.message);
      } else {
        setErrorMsg('Failed to fetch appointment records.');
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAppointments();
  }, []);

  const handleCancelSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!cancellingId || !cancelReason.trim()) return;

    setCancelling(true);
    setErrorMsg(null);
    try {
      await apiClient(`/appointments/${cancellingId}/cancel`, {
        method: 'POST',
        body: JSON.stringify({ cancellationReason: cancelReason.trim() }),
      });
      setActionSuccess('Appointment successfully cancelled.');
      setCancellingId(null);
      setCancelReason('');
      await fetchAppointments();
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorMsg(err.message);
      } else {
        setErrorMsg('Failed to cancel appointment.');
      }
    } finally {
      setCancelling(false);
    }
  };

  const formatDate = (isoString: string) => {
    return new Date(isoString).toLocaleString('en-IN', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div style={{ maxWidth: '1000px', margin: '2rem auto', padding: '0 1rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontSize: '1.875rem', fontWeight: 700, margin: '0 0 0.5rem 0' }}>
            My Appointments
          </h1>
          <p style={{ color: 'var(--color-text-muted)', margin: 0, fontSize: '0.95rem' }}>
            Track and manage your upcoming consultations and visit history.
          </p>
        </div>

        <Link
          to="/providers"
          style={{
            backgroundColor: 'var(--color-primary)',
            color: '#ffffff',
            padding: '0.65rem 1.25rem',
            borderRadius: 'var(--radius-md)',
            textDecoration: 'none',
            fontWeight: 600,
            fontSize: '0.9rem',
          }}
        >
          Book New Consultation
        </Link>
      </div>

      {actionSuccess && <AlertBanner type="success" message={actionSuccess} onClose={() => setActionSuccess(null)} />}
      {errorMsg && <AlertBanner type="danger" message={errorMsg} onClose={() => setErrorMsg(null)} />}

      {loading ? (
        <div style={{ display: 'flex', justifyContent: 'center', padding: '4rem 0' }}>
          <LoadingSpinner message="Loading your appointments..." />
        </div>
      ) : appointments.length === 0 ? (
        <div
          style={{
            textAlign: 'center',
            padding: '3rem 1.5rem',
            backgroundColor: 'var(--color-bg-card)',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
          }}
        >
          <p style={{ color: 'var(--color-text-muted)', fontSize: '1.05rem', marginBottom: '1.25rem' }}>
            You do not have any appointments recorded yet.
          </p>
          <Link
            to="/providers"
            style={{
              backgroundColor: 'var(--color-primary)',
              color: '#ffffff',
              padding: '0.65rem 1.25rem',
              borderRadius: 'var(--radius-md)',
              textDecoration: 'none',
              fontWeight: 600,
            }}
          >
            Explore Healthcare Providers
          </Link>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          {appointments.map((a) => {
            const canCancel = a.status === 'CONFIRMED' || a.status === 'PENDING';
            return (
              <div
                key={a.id}
                style={{
                  backgroundColor: 'var(--color-bg-card)',
                  borderRadius: 'var(--radius-lg)',
                  padding: '1.5rem',
                  border: '1px solid var(--color-border)',
                  boxShadow: 'var(--shadow-sm)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  flexWrap: 'wrap',
                  gap: '1.25rem',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.5rem' }}>
                    <span style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontWeight: 600 }}>
                      Ref: {a.bookingReference}
                    </span>
                    <AppointmentStatusBadge status={a.status} />
                  </div>

                  <h2 style={{ fontSize: '1.25rem', fontWeight: 700, margin: '0 0 0.25rem 0', color: 'var(--color-text-main)' }}>
                    {a.providerName}
                  </h2>
                  <div style={{ color: 'var(--color-primary)', fontWeight: 600, fontSize: '0.9rem', marginBottom: '0.5rem' }}>
                    {a.providerTitle} &bull; {a.facilityName}
                  </div>

                  <div style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '0.35rem' }}>
                    <strong>Scheduled:</strong> {formatDate(a.scheduledStart)}
                  </div>

                  <div style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                    <strong>Location:</strong> {a.facilityAddress}
                  </div>

                  {a.reasonForVisit && (
                    <div style={{ marginTop: '0.5rem', fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                      <strong>Reason:</strong> {a.reasonForVisit}
                    </div>
                  )}

                  {a.cancellationReason && (
                    <div style={{ marginTop: '0.5rem', fontSize: '0.85rem', color: 'var(--color-danger)' }}>
                      <strong>Cancellation Reason:</strong> {a.cancellationReason}
                    </div>
                  )}
                </div>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', justifyContent: 'center' }}>
                  {canCancel && (
                    <button
                      onClick={() => {
                        setCancellingId(a.id);
                        setCancelReason('');
                      }}
                      style={{
                        backgroundColor: 'transparent',
                        border: '1px solid var(--color-danger)',
                        color: 'var(--color-danger)',
                        padding: '0.5rem 1rem',
                        borderRadius: 'var(--radius-md)',
                        fontWeight: 600,
                        fontSize: '0.85rem',
                        cursor: 'pointer',
                      }}
                    >
                      Cancel Appointment
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Cancellation Modal Dialog */}
      {cancellingId && (
        <div
          style={{
            position: 'fixed',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            backgroundColor: 'rgba(0, 0, 0, 0.5)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 100,
            padding: '1rem',
          }}
        >
          <div
            style={{
              backgroundColor: '#ffffff',
              borderRadius: 'var(--radius-lg)',
              maxWidth: '450px',
              width: '100%',
              padding: '1.75rem',
              boxShadow: 'var(--shadow-lg)',
            }}
          >
            <h3 style={{ margin: '0 0 0.5rem 0', fontSize: '1.2rem', fontWeight: 700 }}>
              Cancel Appointment
            </h3>
            <p style={{ color: 'var(--color-text-muted)', fontSize: '0.875rem', marginBottom: '1rem' }}>
              Are you sure you want to cancel this appointment? The doctor's slot will be released for other patients.
            </p>

            <form onSubmit={handleCancelSubmit}>
              <div style={{ marginBottom: '1.25rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '0.35rem' }}>
                  Reason for cancellation
                </label>
                <textarea
                  value={cancelReason}
                  onChange={(e) => setCancelReason(e.target.value)}
                  placeholder="e.g. Schedule conflict, feeling better, travelling..."
                  required
                  rows={3}
                  style={{
                    width: '100%',
                    padding: '0.6rem',
                    borderRadius: 'var(--radius-md)',
                    border: '1px solid var(--color-border)',
                    fontSize: '0.9rem',
                    boxSizing: 'border-box',
                  }}
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button
                  type="button"
                  onClick={() => setCancellingId(null)}
                  disabled={cancelling}
                  style={{
                    backgroundColor: 'transparent',
                    border: '1px solid var(--color-border)',
                    padding: '0.5rem 1rem',
                    borderRadius: 'var(--radius-md)',
                    cursor: 'pointer',
                    fontWeight: 600,
                  }}
                >
                  Keep Appointment
                </button>
                <button
                  type="submit"
                  disabled={cancelling || !cancelReason.trim()}
                  style={{
                    backgroundColor: 'var(--color-danger)',
                    color: '#ffffff',
                    border: 'none',
                    padding: '0.5rem 1rem',
                    borderRadius: 'var(--radius-md)',
                    cursor: cancelling ? 'not-allowed' : 'pointer',
                    fontWeight: 600,
                  }}
                >
                  {cancelling ? 'Cancelling...' : 'Confirm Cancellation'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
