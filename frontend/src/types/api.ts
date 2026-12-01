export interface HealthResponse {
  status: string;
  application: string;
  version: string;
  environment: string;
  timestamp: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface ApiErrorResponse {
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
  errors?: ValidationErrorDetail[];
}

export interface ValidationErrorDetail {
  field: string;
  message: string;
  rejectedValue?: unknown;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export type RoleName = 'PATIENT' | 'DOCTOR' | 'CLINIC_ADMIN' | 'HOSPITAL_ADMIN' | 'PLATFORM_ADMIN';

export type AccountStatus = 'ACTIVE' | 'SUSPENDED' | 'DEACTIVATED';

export interface UserSummary {
  id: string;
  email: string;
  phone?: string;
  fullName: string;
  accountStatus: AccountStatus;
  roles: RoleName[];
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserSummary;
}

export type VerificationStatus =
  | 'PENDING'
  | 'UNDER_REVIEW'
  | 'VERIFIED'
  | 'REJECTED'
  | 'SUSPENDED'
  | 'EXPIRED';

export interface Specialty {
  id: string;
  name: string;
  slug: string;
  description: string;
}

export type FacilityType =
  | 'HOSPITAL'
  | 'CLINIC'
  | 'COMMUNITY_HEALTH_CENTRE'
  | 'PRIMARY_HEALTH_CENTRE'
  | 'DIAGNOSTIC_CENTRE';

export interface HealthcareFacility {
  id: string;
  name: string;
  facilityType: FacilityType;
  addressLine: string;
  city: string;
  state: string;
  postalCode?: string;
  latitude?: number;
  longitude?: number;
  phone?: string;
  email?: string;
  operatingHours?: string;
  accessibilityInfo?: string;
  verificationStatus: VerificationStatus;
  verificationNotes?: string;
  verifiedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Qualification {
  degree: string;
  institution: string;
  completionYear?: number;
}

export interface ProfessionalRegistration {
  registrationNumber: string;
  medicalCouncil: string;
  registrationYear?: number;
  expiryDate?: string;
}

export interface ProviderFacilityAffiliation {
  facilityId: string;
  facilityName: string;
  relationshipType: string;
  consultationFee?: number;
  currency?: string;
  active: boolean;
}

export interface ProviderProfile {
  id: string;
  userId: string;
  professionalName: string;
  professionalTitle: string;
  yearsOfExperience?: number;
  biography?: string;
  languagesSpoken?: string;
  verificationStatus: VerificationStatus;
  verificationNotes?: string;
  verifiedAt?: string;
  verifiedByUserId?: string;
  specialties: Specialty[];
  qualifications: Qualification[];
  registration?: ProfessionalRegistration;
  facilityAssociations: ProviderFacilityAffiliation[];
  createdAt: string;
  updatedAt: string;
}

export interface ProviderSearchResult {
  providerId: string;
  userId: string;
  professionalName: string;
  professionalTitle: string;
  yearsOfExperience?: number;
  biography?: string;
  languagesSpoken?: string;
  verificationStatus: VerificationStatus;
  specialties: Specialty[];
  facilityAssociations: ProviderFacilityAffiliation[];
}

export type SlotStatus = 'AVAILABLE' | 'HELD' | 'BOOKED' | 'CANCELLED';

export interface AppointmentSlot {
  id: string;
  providerId: string;
  providerName: string;
  facilityId: string;
  facilityName: string;
  slotDate: string;
  startTime: string;
  endTime: string;
  status: SlotStatus;
}

export type AppointmentStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'CANCELLED'
  | 'REJECTED'
  | 'COMPLETED'
  | 'NO_SHOW';

export interface StatusHistory {
  id: string;
  fromStatus?: AppointmentStatus;
  toStatus: AppointmentStatus;
  reason?: string;
  changedByUserId?: string;
  createdAt: string;
}

export interface Appointment {
  id: string;
  bookingReference: string;
  patientId: string;
  patientName: string;
  patientEmail: string;
  patientPhone?: string;
  providerId: string;
  providerName: string;
  providerTitle: string;
  facilityId: string;
  facilityName: string;
  facilityAddress: string;
  slotId: string;
  scheduledStart: string;
  scheduledEnd: string;
  status: AppointmentStatus;
  reasonForVisit?: string;
  cancellationReason?: string;
  cancelledByUserId?: string;
  cancelledAt?: string;
  statusHistory: StatusHistory[];
  createdAt: string;
  updatedAt: string;
}

export interface ProviderSchedule {
  id: string;
  providerId: string;
  providerName: string;
  facilityId: string;
  facilityName: string;
  dayOfWeek: string;
  startTime: string;
  endTime: string;
  slotDurationMinutes: number;
  breakStartTime?: string;
  breakEndTime?: string;
  active: boolean;
}

export interface ProviderBlockedDate {
  id: string;
  providerId: string;
  facilityId?: string;
  blockedDate: string;
  reason?: string;
}

export interface FacilityProvider {
  associationId: string;
  providerId: string;
  professionalName: string;
  professionalTitle: string;
  verificationStatus: VerificationStatus;
  relationshipType: string;
  consultationFee?: number;
  currency?: string;
  active: boolean;
}
