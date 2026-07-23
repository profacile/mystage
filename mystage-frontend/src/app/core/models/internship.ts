export type RemoteType = 'FULL' | 'HYBRID' | 'ON_SITE';
export type InternshipStatus = 'DRAFT' | 'PUBLISHED' | 'CLOSED';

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
}

export interface InternshipSearchRequest {
  keyword?: string;
  company?: string;
  sector?: string;
  location?: string;
  remote?: RemoteType;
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
}
