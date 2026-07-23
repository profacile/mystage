export type ApplicationStatus =
  'PENDING'
  | 'REVIEWED'
  | 'ACCEPTED_BY_COMPANY'
  | 'MATCH_CONFIRMED'
  | 'REJECTED'
  | 'DECLINED_BY_STUDENT';

export type ApplicationAdminStatus =
  'NOT_STARTED'
  | 'CONTACTED_BOTH'
  | 'DOCUMENTS_REQUESTED'
  | 'DOCUMENTS_RECEIVED'
  | 'DOCUMENTS_VALIDATED'
  | 'READY_TO_START'
  | 'BLOCKED';

export type InternshipTaskStatus =
  'PLANNED'
  | 'SUBMITTED'
  | 'APPROVED'
  | 'CHANGES_REQUESTED';

export interface InternshipTaskResponse {
  id: number;
  applicationId: number;
  title: string;
  description?: string;
  expectedDeliverable?: string;
  dueDate?: string;
  position: number;
  deliverableUrl?: string;
  studentComment?: string;
  reviewComment?: string;
  submittedAt?: string;
  reviewedAt?: string;
  status: InternshipTaskStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateInternshipTaskRequest {
  title: string;
  description?: string;
  expectedDeliverable?: string;
  dueDate?: string;
}

export interface SubmitInternshipTaskRequest {
  deliverableUrl: string;
  studentComment?: string;
}

export interface ReviewInternshipTaskRequest {
  status: 'APPROVED' | 'CHANGES_REQUESTED';
  reviewComment?: string;
}

export interface ApplicationResponse {
  id: number;
  studentId: number;
  studentFirstName: string;
  studentLastName: string;
  studentCvUrl: string;
  internshipId: number;
  internshipTitle: string;
  companyName: string;
  companyEmail: string;
  coverLetter: string;
  cvUrl: string;
  status: ApplicationStatus;
  adminStatus: ApplicationAdminStatus;
  adminNotes: string;
  conventionUrl?: string;
  companyCompletedConventionUrl?: string;
  appliedAt: string;
}

export interface ApplyRequest {
  coverLetter?: string;
  cvUrl?: string;
}
