export type ApplicationStatus = 'PENDING' | 'REVIEWED' | 'ACCEPTED' | 'REJECTED';

export interface ApplicationResponse {
  id: number;
  studentId: number;
  studentFirstName: string;
  studentLastName: string;
  studentCvUrl: string;
  internshipId: number;
  internshipTitle: string;
  coverLetter: string;
  cvUrl: string;
  status: ApplicationStatus;
  appliedAt: string;
}

export interface ApplyRequest {
  coverLetter?: string;
  cvUrl?: string;
}
