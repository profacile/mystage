export interface CompanyResponse {
  id: number;
  email: string;
  name: string;
  sector: string;
  size: string;
  description: string;
  website: string;
  logoUrl: string;
}

export interface UpdateCompanyRequest {
  name?: string;
  sector?: string;
  size?: string;
  description?: string;
  website?: string;
  logoUrl?: string;
}
