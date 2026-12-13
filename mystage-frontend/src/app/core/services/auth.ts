import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import {
  AuthResponse,
  LoginRequest,
  RegisterStudentRequest,
  RegisterCompanyRequest,
  RegisterAdminRequest,
  RegisterSchoolRequest
} from '../models/auth';
import { Role } from '../models/user';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly API       = `${environment.apiBaseUrl}/auth`;
  private readonly TOKEN_KEY = 'access_token';
  private readonly ROLE_KEY  = 'role';
  private readonly NAME_KEY  = 'display_name';

  isLoggedIn  = signal<boolean>(this.hasToken());
  currentRole = signal<Role | null>(this.getRole());
  currentName = signal<string | null>(localStorage.getItem('display_name'));

  constructor(private http: HttpClient, private router: Router) {

    if (this.hasToken() && this.isTokenExpired()) {
      this.logout();
    }

    window.addEventListener('storage', (event) => {
      if (event.key === this.TOKEN_KEY || event.key === this.ROLE_KEY || event.key === this.NAME_KEY) {
        const hasToken = !!localStorage.getItem(this.TOKEN_KEY);
        this.isLoggedIn.set(hasToken);
        this.currentRole.set(hasToken ? this.getRole() : null);
        this.currentName.set(hasToken ? localStorage.getItem(this.NAME_KEY) : null);
        if (!hasToken) this.router.navigate(['/']);
      }
    });
  }

  registerStudent(request: RegisterStudentRequest) {
    return this.http.post<AuthResponse>(`${this.API}/register/student`, request).pipe(
      tap(res => this.saveSession(res))
    );
  }

  registerCompany(request: RegisterCompanyRequest) {
    return this.http.post<AuthResponse>(`${this.API}/register/company`, request).pipe(
      tap(res => this.saveSession(res))
    );
  }

  registerSchool(request: RegisterSchoolRequest) {
    return this.http.post<AuthResponse>(`${this.API}/register/school`, request).pipe(
      tap(res => this.saveSession(res))
    );
  }

  registerAdmin(request: RegisterAdminRequest) {
    return this.http.post<AuthResponse>(`${this.API}/register/admin`, request).pipe(
      tap(res => this.saveSession(res, '/admin'))
    );
  }

  login(request: LoginRequest) {
    return this.http.post<AuthResponse>(`${this.API}/login`, request).pipe(
      tap(res => this.saveSession(res))
    );
  }

forgotPassword(email: string) {
  return this.http.post(`${this.API}/forgot-password`, { email });
}

resetPassword(token: string, newPassword: string) {
  return this.http.post(`${this.API}/reset-password`, { token, newPassword });
}


  logout() {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.NAME_KEY);
    this.isLoggedIn.set(false);
    this.currentRole.set(null);
    this.currentName.set(null);
    this.router.navigate(['/']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  private saveSession(res: AuthResponse, redirectTo = res.role === 'SCHOOL' ? '/school' : '/') {
    localStorage.setItem(this.TOKEN_KEY, res.accessToken);
    localStorage.setItem(this.ROLE_KEY, res.role);
    localStorage.setItem(this.NAME_KEY, res.name);
    this.isLoggedIn.set(true);
    this.currentRole.set(res.role as Role);
    this.currentName.set(res.name);
    this.router.navigate([redirectTo]);
  }

  private hasToken(): boolean {
    return !!localStorage.getItem(this.TOKEN_KEY);
  }

  private getRole(): Role | null {
    return localStorage.getItem(this.ROLE_KEY) as Role | null;
  }

  private isTokenExpired(): boolean {
    const token = this.getToken();
    if (!token) return true;
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }
}
