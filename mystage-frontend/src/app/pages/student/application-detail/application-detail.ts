import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ApplicationService } from '../../../core/services/application';
import { ApplicationResponse, InternshipTaskResponse, InternshipTaskStatus } from '../../../core/models/application';
import { FileUploadService } from '../../../core/services/file-upload';
import { ToastService } from '../../../core/services/toast';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-application-detail',
  imports: [RouterLink, DatePipe, FormsModule],
  templateUrl: './application-detail.html',
  styleUrl: './application-detail.css'
})
export class ApplicationDetail implements OnInit {

  application = signal<ApplicationResponse | null>(null);
  tasks       = signal<InternshipTaskResponse[]>([]);
  loading     = signal(true);
  uploadingTaskId = signal<number | null>(null);
  uploadingConvention = signal(false);
  taskComments: Record<number, string> = {};

  constructor(
    private route: ActivatedRoute,
    private applicationService: ApplicationService,
    public fileUploadService: FileUploadService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.applicationService.getById(id).subscribe({
      next: (res) => {
        this.application.set(res);
        if (res.status === 'MATCH_CONFIRMED') {
          this.loadTasks(res.id);
        }
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  companyMailto(): string {
    const app = this.application();
    if (!app?.companyEmail) {
      return '#';
    }

    const subject = encodeURIComponent(`Suite candidature StageFacile - ${app.internshipTitle}`);
    const body = encodeURIComponent(
      `Bonjour,\n\nMa candidature pour le stage "${app.internshipTitle}" a ete acceptee sur StageFacile.\n\nJe vous contacte afin d'organiser les prochaines etapes: entretien final, convention de stage et date de demarrage.\n\nBien cordialement,`
    );

    return `mailto:${app.companyEmail}?subject=${subject}&body=${body}`;
  }

  confirmMatch() {
    const app = this.application();
    if (!app) return;

    this.applicationService.confirmByStudent(app.id).subscribe({
      next: (updated) => {
        this.application.set(updated);
        this.loadTasks(updated.id);
        this.toast.success('Votre confirmation a ete envoyee. StageFacile va suivre le dossier administratif.');
      }
    });
  }

  declineMatch() {
    const app = this.application();
    if (!app) return;
    if (!confirm('Decliner cette proposition de stage ?')) return;

    this.applicationService.declineByStudent(app.id).subscribe({
      next: (updated) => {
        this.application.set(updated);
        this.toast.success('Votre reponse a ete transmise a l entreprise.');
      }
    });
  }

  loadTasks(applicationId: number) {
    this.applicationService.getTasks(applicationId).subscribe({
      next: (tasks) => {
        this.tasks.set(tasks);
        tasks.forEach(task => {
          this.taskComments[task.id] = task.studentComment || '';
        });
      }
    });
  }

  submitDeliverable(task: InternshipTaskResponse, event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    const upload$ = file.type.startsWith('image/')
      ? this.fileUploadService.uploadImage(file)
      : this.fileUploadService.uploadPdf(file);

    this.uploadingTaskId.set(task.id);
    upload$.subscribe({
      next: (res) => {
        this.applicationService.submitTask(task.id, {
          deliverableUrl: res.url,
          studentComment: this.taskComments[task.id]
        }).subscribe({
          next: (updated) => {
            this.tasks.update(tasks => tasks.map(item => item.id === updated.id ? updated : item));
            this.uploadingTaskId.set(null);
            this.toast.success('Livrable depose. Le maitre de stage pourra le valider.');
          },
          error: () => this.uploadingTaskId.set(null)
        });
      },
      error: () => {
        this.uploadingTaskId.set(null);
        this.toast.error('Impossible d uploader ce livrable.');
      }
    });
  }

  uploadConvention(event: Event) {
    const app = this.application();
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!app || !file) return;

    this.uploadingConvention.set(true);
    this.fileUploadService.uploadPdf(file).subscribe({
      next: (res) => {
        this.applicationService.uploadStudentConvention(app.id, res.url).subscribe({
          next: (updated) => {
            this.application.set(updated);
            this.uploadingConvention.set(false);
            this.toast.success("Convention envoyee a l'entreprise.");
          },
          error: () => this.uploadingConvention.set(false)
        });
      },
      error: () => {
        this.uploadingConvention.set(false);
        this.toast.error('Impossible d uploader la convention.');
      }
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
}
