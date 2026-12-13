import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { StudentResponse, UpdateStudentRequest } from '../models/student';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class StudentService {

  private readonly API = `${environment.apiBaseUrl}/students`;

  constructor(private http: HttpClient) {}

  getMyProfile() {
    return this.http.get<StudentResponse>(`${this.API}/me`);
  }

  updateProfile(request: UpdateStudentRequest) {
    return this.http.put<StudentResponse>(`${this.API}/me`, request);
  }

  joinSchool(joinCode: string) {
    return this.http.post<StudentResponse>(`${this.API}/me/school`, { joinCode });
  }

  leaveSchool() {
    return this.http.delete<StudentResponse>(`${this.API}/me/school`);
  }

  deleteAccount() {
    return this.http.delete<void>(`${this.API}/me`);
  }
}
