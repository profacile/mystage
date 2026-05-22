import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { PageResponse } from '../models/user';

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

@Injectable({ providedIn: 'root' })
export class AdminService {

  private readonly API = 'http://localhost:8080/api/v1/users';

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
}
