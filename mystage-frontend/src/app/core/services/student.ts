import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { StudentResponse, UpdateStudentRequest } from '../models/student';

@Injectable({ providedIn: 'root' })
export class StudentService {

  private readonly API = 'http://localhost:8080/api/v1/students';

  constructor(private http: HttpClient) {}

  getMyProfile() {
    return this.http.get<StudentResponse>(`${this.API}/me`);
  }

  updateProfile(request: UpdateStudentRequest) {
    return this.http.put<StudentResponse>(`${this.API}/me`, request);
  }

  deleteAccount() {
    return this.http.delete<void>(`${this.API}/me`);
  }
}
