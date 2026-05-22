import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CompanyResponse, UpdateCompanyRequest } from '../models/company';

@Injectable({ providedIn: 'root' })
export class CompanyService {

  private readonly API = 'http://localhost:8080/api/v1/companies';

  constructor(private http: HttpClient) {}

  getMyProfile() {
    return this.http.get<CompanyResponse>(`${this.API}/me`);
  }

  updateProfile(request: UpdateCompanyRequest) {
    return this.http.put<CompanyResponse>(`${this.API}/me`, request);
  }
}
