import { ApplicationAdminStatus, ApplicationStatus, InternshipTaskResponse } from './application';

export interface SchoolResponse {
  id: number;
  email: string;
  name: string;
  city?: string;
  contactName?: string;
  phone?: string;
  website?: string;
  joinCode: string;
  studentCount: number;
}

export interface UpdateSchoolRequest {
  name?: string;
  city?: string;
  contactName?: string;
  phone?: string;
  website?: string;
}

export interface SchoolApplicationResponse {
  id: number;
  internshipId: number;
  internshipTitle: string;
  companyName: string;
  location?: string;
  startDate?: string;
  durationWeeks?: number;
  status: ApplicationStatus;
  adminStatus: ApplicationAdminStatus;
  conventionSent: boolean;
  conventionCompleted: boolean;
  tasksTotal: number;
  tasksApproved: number;
  tasksToReview: number;
  appliedAt: string;
}

export interface SchoolStudentResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  fieldOfStudy?: string;
  graduationYear?: number;
  cvUrl?: string;
  applications: SchoolApplicationResponse[];
}

export interface SchoolApplicationDetailResponse {
  application: SchoolApplicationResponse;
  studentId: number;
  studentFirstName: string;
  studentLastName: string;
  studentEmail: string;
  companyEmail: string;
  conventionUrl?: string;
  companyCompletedConventionUrl?: string;
  tasks: InternshipTaskResponse[];
}

/** Situation d'un étudiant vue par l'école, du plus avancé au moins avancé. */
export type SchoolStudentStage = 'IN_INTERNSHIP' | 'MATCHED' | 'SEARCHING' | 'NO_APPLICATION';

export function studentStage(student: SchoolStudentResponse): SchoolStudentStage {
  const apps = student.applications;
  if (apps.length === 0) return 'NO_APPLICATION';
  if (apps.some(a => a.status === 'MATCH_CONFIRMED' && a.adminStatus === 'READY_TO_START')) return 'IN_INTERNSHIP';
  if (apps.some(a => a.status === 'MATCH_CONFIRMED' || a.status === 'ACCEPTED_BY_COMPANY')) return 'MATCHED';
  return 'SEARCHING';
}

export const STAGE_LABELS: Record<SchoolStudentStage, string> = {
  IN_INTERNSHIP: 'En stage',
  MATCHED: 'Stage trouvé',
  SEARCHING: 'En recherche',
  NO_APPLICATION: 'Aucune candidature'
};

export const STAGE_CLASSES: Record<SchoolStudentStage, string> = {
  IN_INTERNSHIP: 'bg-green-100 text-green-700',
  MATCHED: 'bg-emerald-100 text-emerald-700',
  SEARCHING: 'bg-blue-100 text-blue-700',
  NO_APPLICATION: 'bg-gray-100 text-gray-600'
};

export const APPLICATION_STATUS_LABELS: Record<ApplicationStatus, string> = {
  PENDING: 'En attente',
  REVIEWED: 'En cours d\'examen',
  ACCEPTED_BY_COMPANY: 'Accepté par l\'entreprise',
  MATCH_CONFIRMED: 'Match confirmé',
  REJECTED: 'Refusé',
  DECLINED_BY_STUDENT: 'Décliné par l\'étudiant'
};

export const ADMIN_STATUS_LABELS: Record<ApplicationAdminStatus, string> = {
  NOT_STARTED: 'À traiter',
  CONTACTED_BOTH: 'Étudiant et entreprise contactés',
  DOCUMENTS_REQUESTED: 'Documents demandés',
  DOCUMENTS_RECEIVED: 'Documents reçus',
  DOCUMENTS_VALIDATED: 'Documents validés',
  READY_TO_START: 'Prêt à démarrer',
  BLOCKED: 'Bloqué'
};
