import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class FileUploadService {

  private readonly API = 'http://localhost:8080/api/v1/files/upload';

  constructor(private http: HttpClient) {}

  uploadPdf(file: File): Observable<{ url: string }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ url: string }>(this.API, formData);
  }
}
