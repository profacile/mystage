import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { PageResponse } from '../models/user';
import { ApplicationAdminStatus, ApplicationResponse } from '../models/application';
import { environment } from '../../../environments/environment';

export interface UserResponse {
  id: number;
  email: string;
  role: string;
  enabled: boolean;
  createdAt: string;
}

export interface UpdateUserRequest {
  role?: string;
  enabled?: boolean;
}

export interface UpdateApplicationAdminRequest {
  adminStatus?: ApplicationAdminStatus;
  adminNotes?: string;
}

@Injectable({ providedIn: 'root' })
export class AdminService {

  private readonly API = `${environment.apiBaseUrl}/users`;
  private readonly APPLICATIONS_API = `${environment.apiBaseUrl}/applications`;

  constructor(private http: HttpClient) {}

  getUsers(page = 0, size = 20) {
    return this.http.get<PageResponse<UserResponse>>(
      this.API, { params: { page, size } }
    );
  }

  getUserById(id: number) {
    return this.http.get<UserResponse>(`${this.API}/${id}`);
  }

  updateUser(id: number, request: UpdateUserRequest) {
    return this.http.put<UserResponse>(`${this.API}/${id}`, request);
  }

  deleteUser(id: number) {
    return this.http.delete<void>(`${this.API}/${id}`);
  }

  getMatches(page = 0, size = 50) {
    return this.http.get<PageResponse<ApplicationResponse>>(
      `${this.APPLICATIONS_API}/admin/matches`, { params: { page, size } }
    );
  }

  updateApplicationFollowUp(applicationId: number, request: UpdateApplicationAdminRequest) {
    return this.http.patch<ApplicationResponse>(
      `${this.APPLICATIONS_API}/${applicationId}/admin-follow-up`,
      request
    );
  }
}
