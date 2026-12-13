import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CreateJobAlertRequest, JobAlertResponse } from '../models/job-alert';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class JobAlertService {

  private readonly API = `${environment.apiBaseUrl}/students/me/alerts`;

  constructor(private http: HttpClient) {}

  getMyAlerts() {
    return this.http.get<JobAlertResponse[]>(this.API);
  }

  create(request: CreateJobAlertRequest) {
    return this.http.post<JobAlertResponse>(this.API, request);
  }

  delete(id: number) {
    return this.http.delete<void>(`${this.API}/${id}`);
  }
}
