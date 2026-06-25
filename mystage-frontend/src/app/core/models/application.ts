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
  appliedAt: string;
}

export interface ApplyRequest {
  coverLetter?: string;
  cvUrl?: string;
}
