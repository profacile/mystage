export interface StudentResponse {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  school: string;
  fieldOfStudy: string;
  graduationYear: number;
  bio: string;
  cvUrl: string;
  skills: string[];
  linkedSchoolId?: number | null;
  linkedSchoolName?: string | null;
}

export interface UpdateStudentRequest {
  firstName?: string;
  lastName?: string;
  school?: string;
  fieldOfStudy?: string;
  graduationYear?: number;
  bio?: string;
  cvUrl?: string;
  skills?: string[];
}
