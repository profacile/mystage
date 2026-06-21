import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ApplicationService } from '../../../core/services/application';
import { InternshipService } from '../../../core/services/internship';
import { AuthService } from '../../../core/services/auth';
import { ApplicationResponse, ApplicationStatus } from '../../../core/models/application';
import { InternshipResponse } from '../../../core/models/internship';
import { FileUploadService } from '../../../core/services/file-upload';
import { environment } from '../../../../environments/environment';

export interface StudentProfile {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  school: string;
  fieldOfStudy: string;
  graduationYear: number;
  bio: string;
  cvUrl: string;
  skills: string[];
}

@Component({
  selector: 'app-applications',
  imports: [RouterLink, DatePipe],
  templateUrl: './applications.html',
  styleUrl: './applications.css'
})
export class Applications implements OnInit {

  applications  = signal<ApplicationResponse[]>([]);
  internship    = signal<InternshipResponse | null>(null);
  loading       = signal(true);
  selectedApp   = signal<ApplicationResponse | null>(null);
  selectedStudent = signal<StudentProfile | null>(null);
  loadingStudent  = signal(false);
  internshipId  = 0;

  private readonly API = environment.apiBaseUrl;

  constructor(
    private route: ActivatedRoute,
    private applicationService: ApplicationService,
    private internshipService: InternshipService,
    public authService: AuthService,
    private http: HttpClient,
    public fileUploadService: FileUploadService
  ) {}

  ngOnInit() {
    this.internshipId = Number(this.route.snapshot.paramMap.get('id'));
    this.internshipService.getById(this.internshipId).subscribe({
      next: (res) => this.internship.set(res)
    });
    this.loadApplications();
  }

  loadApplications() {
    this.loading.set(true);
    this.applicationService.getApplicationsForInternship(this.internshipId).subscribe({
      next: (res) => {
        this.applications.set(res.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  openStudent(app: ApplicationResponse) {
    this.selectedApp.set(app);
    this.loadingStudent.set(true);
    this.http.get<StudentProfile>(`${this.API}/students/${app.studentId}`).subscribe({
      next: (student) => {
        this.selectedStudent.set(student);
        this.loadingStudent.set(false);
      },
      error: () => this.loadingStudent.set(false)
    });
  }

  closeStudent() {
    this.selectedStudent.set(null);
    this.selectedApp.set(null);
  }

  updateStatus(applicationId: number, status: ApplicationStatus) {
    this.applicationService.updateStatus(applicationId, status).subscribe({
      next: (updated) => {
        this.applications.update(list =>
          list.map(a => a.id === applicationId ? updated : a)
        );
        if (this.selectedApp()?.id === applicationId) {
          this.selectedApp.set(updated);
        }
      }
    });
  }

  statusLabel(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  '⏳ En attente',
      REVIEWED: '👀 En cours',
      ACCEPTED: '✅ Accepté',
      REJECTED: '❌ Refusé'
    };
    return map[status];
  }

  statusClass(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  'bg-gray-100 text-gray-600',
      REVIEWED: 'bg-blue-100 text-blue-700',
      ACCEPTED: 'bg-green-100 text-green-700',
      REJECTED: 'bg-red-100 text-red-600'
    };
    return map[status];
  }
}
