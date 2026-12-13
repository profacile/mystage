export type RemoteType = 'FULL' | 'HYBRID' | 'ON_SITE';
export type InternshipStatus = 'DRAFT' | 'PUBLISHED' | 'CLOSED';
export type InternshipType = 'ACADEMIC' | 'PROFESSIONAL' | 'WORK_STUDY';

export const INTERNSHIP_TYPE_LABELS: Record<InternshipType, string> = {
  ACADEMIC: 'Stage académique',
  PROFESSIONAL: 'Stage professionnel',
  WORK_STUDY: 'Alternance'
};

export interface InternshipResponse {
  id: number;
  title: string;
  description: string;
  location: string;
  remote: RemoteType;
  startDate: string;
  durationWeeks: number;
  sector: string;
  requiredSkills: string[];
  companyId: number;
  companyName: string;
  companyLogoUrl: string;
  status: InternshipStatus;
  internshipType: InternshipType;
  paid: boolean;
  monthlyCompensation?: number | null;
}

export interface CreateInternshipRequest {
  title: string;
  description: string;
  location?: string;
  remote: RemoteType;
  startDate?: string;
  durationWeeks?: number;
  sector?: string;
  requiredSkills?: string[];
  internshipType?: InternshipType;
  paid?: boolean;
  monthlyCompensation?: number | null;
}

export interface InternshipSearchRequest {
  keyword?: string;
  company?: string;
  sector?: string;
  location?: string;
  remote?: RemoteType;
  internshipType?: InternshipType;
  paidOnly?: boolean;
  maxDurationWeeks?: number;
  page?: number;
  size?: number;
}

export interface UpdateInternshipRequest {
  title?: string;
  description?: string;
  location?: string;
  remote?: RemoteType;
  startDate?: string;
  durationWeeks?: number;
  sector?: string;
  requiredSkills?: string[];
  internshipType?: InternshipType;
  paid?: boolean;
  monthlyCompensation?: number | null;
}
