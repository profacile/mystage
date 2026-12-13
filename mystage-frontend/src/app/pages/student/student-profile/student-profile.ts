import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { JobAlertService } from '../../../core/services/job-alert';
import { JobAlertResponse, alertLabel } from '../../../core/models/job-alert';
import { INTERNSHIP_TYPE_LABELS } from '../../../core/models/internship';
import { forkJoin } from 'rxjs';
import { StudentService } from '../../../core/services/student';
import { ApplicationService } from '../../../core/services/application';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { FileUploadService } from '../../../core/services/file-upload';
import { StudentResponse, UpdateStudentRequest } from '../../../core/models/student';
import { ApplicationResponse } from '../../../core/models/application';

@Component({
  selector: 'app-student-profile',
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './student-profile.html',
  styleUrl: './student-profile.css'
})
export class StudentProfile implements OnInit {

  profile        = signal<StudentResponse | null>(null);
  applications   = signal<ApplicationResponse[]>([]);
  loading        = signal(true);
  editing        = signal(false);
  saving         = signal(false);
  successMessage = signal('');
  skillsInput    = '';
  joinCode       = '';
  joiningSchool  = signal(false);
  alerts         = signal<JobAlertResponse[]>([]);
  form: UpdateStudentRequest = {};

  constructor(
    private studentService: StudentService,
    private applicationService: ApplicationService,
    private toast: ToastService,
    public fileUploadService: FileUploadService,
    private seo: SeoService,
    private jobAlertService: JobAlertService
  ) {}

  ngOnInit() {
    this.seo.setPage('Mon profil');
    this.jobAlertService.getMyAlerts().subscribe({ next: alerts => this.alerts.set(alerts) });
    forkJoin({
      profile:      this.studentService.getMyProfile(),
      applications: this.applicationService.getMyApplications()
    }).subscribe({
      next: ({ profile, applications }) => {
        this.profile.set(profile);
        this.applications.set(applications.content);
        this.initForm(profile);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  toggleEdit() {
    const p = this.profile();
    if (!this.editing() && p) this.initForm(p);
    this.editing.update(v => !v);
    this.successMessage.set('');
  }

  initForm(p: StudentResponse) {
    this.form = {
      firstName: p.firstName, lastName: p.lastName,
      school: p.school, fieldOfStudy: p.fieldOfStudy,
      graduationYear: p.graduationYear, bio: p.bio,
      cvUrl: p.cvUrl, skills: [...p.skills]
    };
    this.skillsInput = p.skills.join(', ');
  }

  alertText(alert: JobAlertResponse): string {
    return alertLabel(alert, INTERNSHIP_TYPE_LABELS);
  }

  deleteAlert(alert: JobAlertResponse) {
    this.jobAlertService.delete(alert.id).subscribe({
      next: () => { this.alerts.update(list => list.filter(a => a.id !== alert.id)); this.toast.success('Alerte supprimée'); },
      error: () => this.toast.error('Erreur lors de la suppression')
    });
  }

  joinSchool() {
    const code = this.joinCode.trim();
    if (!code) return;
    this.joiningSchool.set(true);
    this.studentService.joinSchool(code).subscribe({
      next: (res) => {
        this.profile.set(res);
        this.joinCode = '';
        this.joiningSchool.set(false);
        this.toast.success(`Vous êtes rattaché·e à ${res.linkedSchoolName}`);
      },
      error: () => { this.joiningSchool.set(false); this.toast.error('Code école invalide'); }
    });
  }

  leaveSchool() {
    if (!confirm('Quitter votre établissement ? Il ne verra plus le suivi de vos candidatures et stages.')) return;
    this.studentService.leaveSchool().subscribe({
      next: (res) => { this.profile.set(res); this.toast.success('Rattachement retiré'); },
      error: () => this.toast.error('Erreur, réessayez')
    });
  }

  saveProfile() {
    this.saving.set(true);
    this.form.skills = this.skillsInput.split(',').map(s => s.trim()).filter(s => s);
    this.studentService.updateProfile(this.form).subscribe({
      next: (res) => {
        this.profile.set(res);
        this.saving.set(false);
        this.editing.set(false);
        this.successMessage.set('Profil mis à jour !');
        this.toast.success('Profil mis à jour !');
      },
      error: () => { this.saving.set(false); this.toast.error('Erreur lors de la mise à jour'); }
    });
  }
}
