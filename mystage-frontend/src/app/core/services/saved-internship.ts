import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { InternshipResponse } from '../models/internship';
import { PageResponse } from '../models/user';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class SavedInternshipService {

  private readonly API = `${environment.apiBaseUrl}/internships`;

  constructor(private http: HttpClient) {}

  save(internshipId: number) {
    return this.http.post<void>(`${this.API}/${internshipId}/save`, {});
  }

  unsave(internshipId: number) {
    return this.http.delete<void>(`${this.API}/${internshipId}/save`);
  }

  isSaved(internshipId: number) {
    return this.http.get<boolean>(`${this.API}/${internshipId}/saved`);
  }

  getSaved(page = 0, size = 20) {
    return this.http.get<PageResponse<InternshipResponse>>(
      `${this.API}/saved`, { params: { page, size } }
    );
  }
}
