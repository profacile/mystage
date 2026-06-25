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

  selectedStudentMailto(): string {
    const student = this.selectedStudent();
    const app = this.selectedApp();
    if (!student?.email || !app) {
      return '#';
    }

    const subject = encodeURIComponent(`Suite candidature MyStage - ${app.internshipTitle}`);
    const body = encodeURIComponent(
      `Bonjour ${student.firstName},\n\nVotre candidature pour le stage "${app.internshipTitle}" a ete acceptee.\n\nNous vous contactons afin d'organiser les prochaines etapes: entretien final, convention de stage et date de demarrage.\n\nBien cordialement,`
    );

    return `mailto:${student.email}?subject=${subject}&body=${body}`;
  }

  statusLabel(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  '⏳ En attente',
      REVIEWED: '👀 En cours',
      ACCEPTED_BY_COMPANY: 'Accepte par l entreprise',
      MATCH_CONFIRMED: 'Match confirme',
      REJECTED: 'Refuse',
      DECLINED_BY_STUDENT: 'Decline par l etudiant'
    };
    return map[status];
  }

  statusClass(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  'bg-gray-100 text-gray-600',
      REVIEWED: 'bg-blue-100 text-blue-700',
      ACCEPTED_BY_COMPANY: 'bg-green-100 text-green-700',
      MATCH_CONFIRMED: 'bg-emerald-100 text-emerald-700',
      REJECTED: 'bg-red-100 text-red-600',
      DECLINED_BY_STUDENT: 'bg-orange-100 text-orange-700'
    };
    return map[status];
  }
}
