import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MatchScoreResponse } from '../models/match-score';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class MatchScoreService {

  private readonly API = `${environment.apiBaseUrl}/match-scores`;

  constructor(private http: HttpClient) {}

  forInternships(ids: number[]) {
    return this.http.get<MatchScoreResponse[]>(`${this.API}/internships`, { params: { ids: ids.join(',') } });
  }

  forApplications(internshipId: number) {
    return this.http.get<MatchScoreResponse[]>(`${this.API}/internships/${internshipId}/applications`);
  }
}
