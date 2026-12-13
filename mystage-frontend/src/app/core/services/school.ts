import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {
  SchoolApplicationDetailResponse,
  SchoolResponse,
  SchoolStudentResponse,
  UpdateSchoolRequest
} from '../models/school';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class SchoolService {

  private readonly API = `${environment.apiBaseUrl}/schools/me`;

  constructor(private http: HttpClient) {}

  getMyProfile() {
    return this.http.get<SchoolResponse>(this.API);
  }

  updateProfile(request: UpdateSchoolRequest) {
    return this.http.put<SchoolResponse>(this.API, request);
  }

  regenerateJoinCode() {
    return this.http.post<SchoolResponse>(`${this.API}/join-code`, {});
  }

  getMyStudents() {
    return this.http.get<SchoolStudentResponse[]>(`${this.API}/students`);
  }

  removeStudent(studentId: number) {
    return this.http.delete<void>(`${this.API}/students/${studentId}`);
  }

  getStudentApplication(applicationId: number) {
    return this.http.get<SchoolApplicationDetailResponse>(`${this.API}/applications/${applicationId}`);
  }
}
