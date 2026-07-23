import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class FileUploadService {

  private readonly API = `${environment.apiBaseUrl}/files`;

  constructor(private http: HttpClient) {}

  uploadPdf(file: File): Observable<{ url: string }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ url: string }>(`${this.API}/upload`, formData);
  }

  uploadImage(file: File): Observable<{ url: string }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ url: string }>(`${this.API}/upload-image`, formData);
  }

  resolveFileUrl(url: string): string {
    if (!url) return '';
    return url.startsWith('/api/v1/files/') ? `${environment.backendOrigin}${url}` : url;
  }

  openPdf(url: string): void {
    if (!url.startsWith('/api/v1/files/')) {
      window.open(url, '_blank', 'noopener,noreferrer');
      return;
    }

    this.http.get(`${environment.backendOrigin}${url}`, { responseType: 'blob' }).subscribe(blob => {
      const objectUrl = URL.createObjectURL(blob);
      window.open(objectUrl, '_blank', 'noopener,noreferrer');
      setTimeout(() => URL.revokeObjectURL(objectUrl), 60_000);
    });
  }

  openFile(url: string): void {
    if (!url) return;
    window.open(this.resolveFileUrl(url), '_blank', 'noopener,noreferrer');
  }
}
