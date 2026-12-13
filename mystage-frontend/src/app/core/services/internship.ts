import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {
  InternshipResponse,
  CreateInternshipRequest,
  UpdateInternshipRequest,
  InternshipSearchRequest
} from '../models/internship';
import { PageResponse } from '../models/user';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class InternshipService {

  private readonly API = `${environment.apiBaseUrl}/internships`;

  constructor(private http: HttpClient) {}

  search(filters: InternshipSearchRequest) {
    let params = new HttpParams();
    if (filters.keyword)  params = params.set('keyword',  filters.keyword);
    if (filters.company)  params = params.set('company',  filters.company);
    if (filters.sector)   params = params.set('sector',   filters.sector);
    if (filters.location) params = params.set('location', filters.location);
    if (filters.remote)   params = params.set('remote',   filters.remote);
    if (filters.internshipType)   params = params.set('internshipType', filters.internshipType);
    if (filters.paidOnly)         params = params.set('paidOnly', true);
    if (filters.maxDurationWeeks) params = params.set('maxDurationWeeks', filters.maxDurationWeeks);
    params = params.set('page', filters.page  ?? 0);
    params = params.set('size', filters.size  ?? 20);
    return this.http.get<PageResponse<InternshipResponse>>(this.API, { params });
  }

  getById(id: number) {
    return this.http.get<InternshipResponse>(`${this.API}/${id}`);
  }

  getMyInternships(page = 0, size = 20) {
    return this.http.get<PageResponse<InternshipResponse>>(
      `${this.API}/mine`, { params: { page, size } }
    );
  }

  create(request: CreateInternshipRequest) {
    return this.http.post<InternshipResponse>(this.API, request);
  }

  publish(id: number) {
    return this.http.patch<InternshipResponse>(`${this.API}/${id}/publish`, {});
  }

  close(id: number) {
    return this.http.patch<InternshipResponse>(`${this.API}/${id}/close`, {});
  }

update(id: number, request: UpdateInternshipRequest) {
  return this.http.put<InternshipResponse>(`${this.API}/${id}`, request);
}

  delete(id: number) {
    return this.http.delete<void>(`${this.API}/${id}`);
  }
}
