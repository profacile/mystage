import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CompanyResponse, UpdateCompanyRequest } from '../models/company';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CompanyService {

  private readonly API = `${environment.apiBaseUrl}/companies`;

  constructor(private http: HttpClient) {}

  getMyProfile() {
    return this.http.get<CompanyResponse>(`${this.API}/me`);
  }

  updateProfile(request: UpdateCompanyRequest) {
    return this.http.put<CompanyResponse>(`${this.API}/me`, request);
  }
}
