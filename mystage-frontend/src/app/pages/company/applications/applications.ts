import { Component, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ApplicationService } from '../../../core/services/application';
import { InternshipService } from '../../../core/services/internship';
import { AuthService } from '../../../core/services/auth';
import { ApplicationResponse, ApplicationStatus, InternshipTaskResponse, InternshipTaskStatus } from '../../../core/models/application';
import { InternshipResponse } from '../../../core/models/internship';
import { FileUploadService } from '../../../core/services/file-upload';
import { environment } from '../../../../environments/environment';
import { MatchScoreService } from '../../../core/services/match-score';
import { MatchScoreResponse, matchClass, matchLabel, matchTooltip } from '../../../core/models/match-score';

type BoardColumnId = 'PENDING' | 'REVIEWED' | 'ACCEPTED_BY_COMPANY' | 'MATCH_CONFIRMED' | 'CLOSED';

interface BoardColumn {
  id: BoardColumnId;
  title: string;
  statuses: ApplicationStatus[];
  /** Statut appliqué quand on dépose une carte ici (null = dépôt impossible). */
  dropStatus: ApplicationStatus | null;
}

/** Statuts que l'entreprise peut encore modifier. */
const MOVABLE: ApplicationStatus[] = ['PENDING', 'REVIEWED', 'ACCEPTED_BY_COMPANY', 'REJECTED'];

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
  imports: [RouterLink, DatePipe, FormsModule],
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
  tasks = signal<InternshipTaskResponse[]>([]);
  loadingTasks = signal(false);
  uploadingConvention = signal(false);
  internshipId  = 0;
  reviewComments: Record<number, string> = {};
  newTask = {
    title: '',
    description: '',
    expectedDeliverable: '',
    dueDate: ''
  };

  private readonly API = environment.apiBaseUrl;

  // ── Compatibilité, tri et vue en colonnes ──
  readonly matchLabel = matchLabel;
  readonly matchClass = matchClass;
  readonly matchTooltip = matchTooltip;
  matchScores = signal<Map<number, MatchScoreResponse>>(new Map());
  sortBy      = signal<'date' | 'score'>('date');
  viewMode    = signal<'list' | 'board'>('list');
  draggedId   = signal<number | null>(null);
  dropTarget  = signal<BoardColumnId | null>(null);

  readonly columns: BoardColumn[] = [
    { id: 'PENDING', title: 'Nouvelles', statuses: ['PENDING'], dropStatus: null },
    { id: 'REVIEWED', title: 'En examen', statuses: ['REVIEWED'], dropStatus: 'REVIEWED' },
    { id: 'ACCEPTED_BY_COMPANY', title: 'Acceptées', statuses: ['ACCEPTED_BY_COMPANY'], dropStatus: 'ACCEPTED_BY_COMPANY' },
    { id: 'MATCH_CONFIRMED', title: 'Match confirmé', statuses: ['MATCH_CONFIRMED'], dropStatus: null },
    { id: 'CLOSED', title: 'Refusées / déclinées', statuses: ['REJECTED', 'DECLINED_BY_STUDENT'], dropStatus: 'REJECTED' }
  ];

  sortedApplications = computed(() => {
    const list = [...this.applications()];
    if (this.sortBy() === 'score') {
      const scores = this.matchScores();
      list.sort((a, b) => (scores.get(b.id)?.score ?? -1) - (scores.get(a.id)?.score ?? -1));
    }
    return list;
  });

  constructor(
    private route: ActivatedRoute,
    private applicationService: ApplicationService,
    private internshipService: InternshipService,
    public authService: AuthService,
    private http: HttpClient,
    public fileUploadService: FileUploadService,
    private matchScoreService: MatchScoreService
  ) {}

  columnApps(column: BoardColumn): ApplicationResponse[] {
    return this.sortedApplications().filter(a => column.statuses.includes(a.status));
  }

  canDrag(app: ApplicationResponse): boolean {
    return MOVABLE.includes(app.status);
  }

  onDragStart(app: ApplicationResponse, event: DragEvent) {
    if (!this.canDrag(app)) { event.preventDefault(); return; }
    this.draggedId.set(app.id);
    event.dataTransfer?.setData('text/plain', String(app.id));
    if (event.dataTransfer) event.dataTransfer.effectAllowed = 'move';
  }

  onDragOver(column: BoardColumn, event: DragEvent) {
    if (!column.dropStatus || this.draggedId() === null) return;
    event.preventDefault(); // autorise le dépôt
    this.dropTarget.set(column.id);
  }

  onDragEnd() {
    this.draggedId.set(null);
    this.dropTarget.set(null);
  }

  onDrop(column: BoardColumn, event: DragEvent) {
    event.preventDefault();
    const id = this.draggedId();
    this.onDragEnd();
    const app = this.applications().find(a => a.id === id);
    if (!app || !column.dropStatus || column.statuses.includes(app.status)) return;
    this.moveTo(app, column.dropStatus);
  }

  /** Changement de statut depuis le tableau (glisser-déposer ou menu). */
  moveTo(app: ApplicationResponse, status: ApplicationStatus) {
    const name = `${app.studentFirstName} ${app.studentLastName}`;
    if (status === 'ACCEPTED_BY_COMPANY' && !confirm(`Accepter la candidature de ${name} ? Un e-mail lui sera envoyé.`)) return;
    if (status === 'REJECTED' && !confirm(`Refuser la candidature de ${name} ? Un e-mail lui sera envoyé.`)) return;
    this.updateStatus(app.id, status);
  }

  /** Ouvre le profil complet : bascule en vue liste où se trouve le panneau détaillé. */
  openFromBoard(app: ApplicationResponse) {
    this.viewMode.set('list');
    this.openStudent(app);
  }

  loadMatchScores() {
    this.matchScoreService.forApplications(this.internshipId).subscribe({
      next: scores => this.matchScores.set(new Map(scores.map(s => [s.targetId, s])))
    });
  }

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
        if (res.content.length) this.loadMatchScores();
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
        if (app.status === 'MATCH_CONFIRMED') {
          this.loadTasks(app.id);
        } else {
          this.tasks.set([]);
        }
        this.loadingStudent.set(false);
      },
      error: () => this.loadingStudent.set(false)
    });
  }

  closeStudent() {
    this.selectedStudent.set(null);
    this.selectedApp.set(null);
    this.tasks.set([]);
  }

  updateStatus(applicationId: number, status: ApplicationStatus) {
    this.applicationService.updateStatus(applicationId, status).subscribe({
      next: (updated) => {
        this.applications.update(list =>
          list.map(a => a.id === applicationId ? updated : a)
        );
        if (this.selectedApp()?.id === applicationId) {
          this.selectedApp.set(updated);
          if (updated.status === 'MATCH_CONFIRMED') {
            this.loadTasks(updated.id);
          }
        }
      }
    });
  }

  loadTasks(applicationId: number) {
    this.loadingTasks.set(true);
    this.applicationService.getTasks(applicationId).subscribe({
      next: (tasks) => {
        this.tasks.set(tasks);
        tasks.forEach(task => this.reviewComments[task.id] = task.reviewComment || '');
        this.loadingTasks.set(false);
      },
      error: () => this.loadingTasks.set(false)
    });
  }

  createTask() {
    const app = this.selectedApp();
    if (!app || !this.newTask.title.trim()) return;

    this.applicationService.createTask(app.id, {
      title: this.newTask.title,
      description: this.newTask.description,
      expectedDeliverable: this.newTask.expectedDeliverable,
      dueDate: this.newTask.dueDate || undefined
    }).subscribe({
      next: (task) => {
        this.tasks.update(tasks => [...tasks, task]);
        this.newTask = { title: '', description: '', expectedDeliverable: '', dueDate: '' };
      }
    });
  }

  reviewTask(task: InternshipTaskResponse, status: 'APPROVED' | 'CHANGES_REQUESTED') {
    this.applicationService.reviewTask(task.id, {
      status,
      reviewComment: this.reviewComments[task.id]
    }).subscribe({
      next: (updated) => {
        this.tasks.update(tasks => tasks.map(item => item.id === updated.id ? updated : item));
      }
    });
  }

  deleteTask(task: InternshipTaskResponse) {
    if (!confirm('Supprimer cette tache de suivi ?')) return;
    this.applicationService.deleteTask(task.id).subscribe({
      next: () => this.tasks.update(tasks => tasks.filter(item => item.id !== task.id))
    });
  }

  uploadCompletedConvention(event: Event) {
    const app = this.selectedApp();
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!app || !file) return;

    this.uploadingConvention.set(true);
    this.fileUploadService.uploadPdf(file).subscribe({
      next: (res) => {
        this.applicationService.uploadCompanyConvention(app.id, res.url).subscribe({
          next: (updated) => {
            this.selectedApp.set(updated);
            this.applications.update(list => list.map(item => item.id === updated.id ? updated : item));
            this.uploadingConvention.set(false);
          },
          error: () => this.uploadingConvention.set(false)
        });
      },
      error: () => this.uploadingConvention.set(false)
    });
  }

  taskStatusLabel(status: InternshipTaskStatus): string {
    const labels: Record<InternshipTaskStatus, string> = {
      PLANNED: 'A faire',
      SUBMITTED: 'A valider',
      APPROVED: 'Validee',
      CHANGES_REQUESTED: 'A reprendre'
    };
    return labels[status];
  }

  taskStatusClass(status: InternshipTaskStatus): string {
    const classes: Record<InternshipTaskStatus, string> = {
      PLANNED: 'bg-gray-100 text-gray-600',
      SUBMITTED: 'bg-blue-100 text-blue-700',
      APPROVED: 'bg-green-100 text-green-700',
      CHANGES_REQUESTED: 'bg-orange-100 text-orange-700'
    };
    return classes[status];
  }

  approvedTasksCount(): number {
    return this.tasks().filter(task => task.status === 'APPROVED').length;
  }

  selectedStudentMailto(): string {
    const student = this.selectedStudent();
    const app = this.selectedApp();
    if (!student?.email || !app) {
      return '#';
    }

    const subject = encodeURIComponent(`Suite candidature StageFacile - ${app.internshipTitle}`);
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
