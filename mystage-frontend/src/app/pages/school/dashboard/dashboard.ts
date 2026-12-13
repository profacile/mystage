import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { SchoolService } from '../../../core/services/school';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import {
  APPLICATION_STATUS_LABELS,
  SchoolApplicationResponse,
  SchoolResponse,
  SchoolStudentResponse,
  SchoolStudentStage,
  STAGE_CLASSES,
  STAGE_LABELS,
  UpdateSchoolRequest,
  studentStage
} from '../../../core/models/school';

type StageFilter = SchoolStudentStage | 'ALL';

interface StudentRow {
  student: SchoolStudentResponse;
  stage: SchoolStudentStage;
  /** Candidature la plus avancée, affichée en résumé. */
  main: SchoolApplicationResponse | null;
}

const STATUS_RANK: Record<string, number> = {
  MATCH_CONFIRMED: 5, ACCEPTED_BY_COMPANY: 4, REVIEWED: 3, PENDING: 2, DECLINED_BY_STUDENT: 1, REJECTED: 0
};

@Component({
  selector: 'app-school-dashboard',
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class SchoolDashboard implements OnInit {

  readonly stageLabels  = STAGE_LABELS;
  readonly stageClasses = STAGE_CLASSES;
  readonly statusLabels = APPLICATION_STATUS_LABELS;
  readonly stages: SchoolStudentStage[] = ['IN_INTERNSHIP', 'MATCHED', 'SEARCHING', 'NO_APPLICATION'];

  school   = signal<SchoolResponse | null>(null);
  students = signal<SchoolStudentResponse[]>([]);
  loading  = signal(true);
  editing  = signal(false);
  saving   = signal(false);
  filter   = signal<StageFilter>('ALL');
  search   = signal('');
  form: UpdateSchoolRequest = {};

  rows = computed<StudentRow[]>(() => this.students().map(student => ({
    student,
    stage: studentStage(student),
    main: [...student.applications].sort((a, b) => STATUS_RANK[b.status] - STATUS_RANK[a.status])[0] ?? null
  })));

  counts = computed(() => {
    const counts: Record<SchoolStudentStage, number> = { IN_INTERNSHIP: 0, MATCHED: 0, SEARCHING: 0, NO_APPLICATION: 0 };
    this.rows().forEach(r => counts[r.stage]++);
    return counts;
  });

  tasksToReview = computed(() =>
    this.students().reduce((sum, s) => sum + s.applications.reduce((n, a) => n + a.tasksToReview, 0), 0));

  filteredRows = computed(() => {
    const term = this.search().trim().toLowerCase();
    return this.rows().filter(r =>
      (this.filter() === 'ALL' || r.stage === this.filter()) &&
      (!term || `${r.student.firstName} ${r.student.lastName} ${r.student.fieldOfStudy ?? ''} ${r.main?.companyName ?? ''}`
        .toLowerCase().includes(term)));
  });

  constructor(
    private schoolService: SchoolService,
    private toast: ToastService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    this.seo.setPage('Espace école');
    forkJoin({ school: this.schoolService.getMyProfile(), students: this.schoolService.getMyStudents() })
      .subscribe({
        next: ({ school, students }) => {
          this.school.set(school);
          this.students.set(students);
          this.loading.set(false);
        },
        error: () => { this.loading.set(false); this.toast.error('Impossible de charger l\'espace école'); }
      });
  }

  copyCode() {
    const code = this.school()?.joinCode;
    if (!code) return;
    navigator.clipboard?.writeText(code)
      .then(() => this.toast.success('Code copié'))
      .catch(() => this.toast.error('Copie impossible, sélectionnez le code manuellement'));
  }

  regenerateCode() {
    if (!confirm('Générer un nouveau code ? L\'ancien ne fonctionnera plus. Les étudiants déjà rattachés le restent.')) return;
    this.schoolService.regenerateJoinCode().subscribe({
      next: school => { this.school.set(school); this.toast.success('Nouveau code généré'); },
      error: () => this.toast.error('Erreur lors de la génération du code')
    });
  }

  removeStudent(row: StudentRow) {
    const name = `${row.student.firstName} ${row.student.lastName}`;
    if (!confirm(`Retirer ${name} de votre établissement ? Vous ne verrez plus le suivi de ses stages.`)) return;
    this.schoolService.removeStudent(row.student.id).subscribe({
      next: () => {
        this.students.update(list => list.filter(s => s.id !== row.student.id));
        this.school.update(s => s ? { ...s, studentCount: s.studentCount - 1 } : s);
        this.toast.success(`${name} a été retiré·e`);
      },
      error: () => this.toast.error('Erreur lors du retrait')
    });
  }

  toggleEdit() {
    const s = this.school();
    if (!this.editing() && s) {
      this.form = { name: s.name, city: s.city, contactName: s.contactName, phone: s.phone, website: s.website };
    }
    this.editing.update(v => !v);
  }

  saveProfile() {
    this.saving.set(true);
    this.schoolService.updateProfile(this.form).subscribe({
      next: school => {
        this.school.set(school);
        this.saving.set(false);
        this.editing.set(false);
        this.toast.success('Profil mis à jour');
      },
      error: () => { this.saving.set(false); this.toast.error('Erreur lors de la mise à jour'); }
    });
  }
}

