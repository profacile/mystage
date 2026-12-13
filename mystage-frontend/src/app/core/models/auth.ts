export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  role: string;
  name: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterStudentRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

export interface RegisterCompanyRequest {
  email: string;
  password: string;
  name: string;
  sector?: string;
  size?: string;
  website?: string;
}

export interface RegisterAdminRequest {
  setupToken: string;
  email: string;
  password: string;
  name: string;
}

export interface RegisterSchoolRequest {
  email: string;
  password: string;
  name: string;
  city?: string;
  contactName?: string;
  phone?: string;
  website?: string;
}
