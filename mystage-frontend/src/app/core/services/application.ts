import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {
  ApplicationResponse,
  ApplyRequest,
  CreateInternshipTaskRequest,
  InternshipTaskResponse,
  ReviewInternshipTaskRequest,
  SubmitInternshipTaskRequest
} from '../models/application';
import { PageResponse } from '../models/user';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ApplicationService {

  private readonly API = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  apply(internshipId: number, request: ApplyRequest) {
    return this.http.post<ApplicationResponse>(
      `${this.API}/internships/${internshipId}/apply`, request
    );
  }

  getMyApplications(page = 0, size = 20) {
    return this.http.get<PageResponse<ApplicationResponse>>(
      `${this.API}/applications/mine`, { params: { page, size } }
    );
  }

  updateStatus(applicationId: number, status: string) {
    return this.http.patch<ApplicationResponse>(
      `${this.API}/applications/${applicationId}/status`, null,
      { params: { status } }
    );
  }

  confirmByStudent(applicationId: number) {
    return this.http.patch<ApplicationResponse>(
      `${this.API}/applications/${applicationId}/confirm`, null
    );
  }

  declineByStudent(applicationId: number) {
    return this.http.patch<ApplicationResponse>(
      `${this.API}/applications/${applicationId}/decline`, null
    );
  }

  getApplicationsForInternship(internshipId: number, page = 0, size = 20) {
    return this.http.get<PageResponse<ApplicationResponse>>(
      `${this.API}/internships/${internshipId}/applications`,
      { params: { page, size } }
    );
  }

  getById(id: number) {
    return this.http.get<ApplicationResponse>(`${this.API}/applications/${id}`);
  }

  getTasks(applicationId: number) {
    return this.http.get<InternshipTaskResponse[]>(`${this.API}/applications/${applicationId}/tasks`);
  }

  createTask(applicationId: number, request: CreateInternshipTaskRequest) {
    return this.http.post<InternshipTaskResponse>(`${this.API}/applications/${applicationId}/tasks`, request);
  }

  submitTask(taskId: number, request: SubmitInternshipTaskRequest) {
    return this.http.patch<InternshipTaskResponse>(`${this.API}/tasks/${taskId}/submit`, request);
  }

  reviewTask(taskId: number, request: ReviewInternshipTaskRequest) {
    return this.http.patch<InternshipTaskResponse>(`${this.API}/tasks/${taskId}/review`, request);
  }

  uploadStudentConvention(applicationId: number, conventionUrl: string) {
    return this.http.patch<ApplicationResponse>(
      `${this.API}/applications/${applicationId}/student-convention`,
      { conventionUrl }
    );
  }

  uploadCompanyConvention(applicationId: number, conventionUrl: string) {
    return this.http.patch<ApplicationResponse>(
      `${this.API}/applications/${applicationId}/company-convention`,
      { conventionUrl }
    );
  }

  deleteTask(taskId: number) {
    return this.http.delete<void>(`${this.API}/tasks/${taskId}`);
  }

  withdraw(applicationId: number) {
    return this.http.delete<void>(`${this.API}/applications/${applicationId}`);
  }
}
