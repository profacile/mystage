import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApplicationResponse, ApplyRequest } from '../models/application';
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

  withdraw(applicationId: number) {
    return this.http.delete<void>(`${this.API}/applications/${applicationId}`);
  }
}
