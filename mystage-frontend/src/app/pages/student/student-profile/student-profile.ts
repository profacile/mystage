import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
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
  imports: [FormsModule, DatePipe],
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
  form: UpdateStudentRequest = {};

  constructor(
    private studentService: StudentService,
    private applicationService: ApplicationService,
    private toast: ToastService,
    public fileUploadService: FileUploadService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    this.seo.setPage('Mon profil');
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
