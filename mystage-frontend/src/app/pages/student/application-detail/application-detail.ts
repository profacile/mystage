import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ApplicationService } from '../../../core/services/application';
import { ApplicationResponse } from '../../../core/models/application';
import { FileUploadService } from '../../../core/services/file-upload';
import { ToastService } from '../../../core/services/toast';

@Component({
  selector: 'app-application-detail',
  imports: [RouterLink, DatePipe],
  templateUrl: './application-detail.html',
  styleUrl: './application-detail.css'
})
export class ApplicationDetail implements OnInit {

  application = signal<ApplicationResponse | null>(null);
  loading     = signal(true);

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

    const subject = encodeURIComponent(`Suite candidature MyStage - ${app.internshipTitle}`);
    const body = encodeURIComponent(
      `Bonjour,\n\nMa candidature pour le stage "${app.internshipTitle}" a ete acceptee sur MyStage.\n\nJe vous contacte afin d'organiser les prochaines etapes: entretien final, convention de stage et date de demarrage.\n\nBien cordialement,`
    );

    return `mailto:${app.companyEmail}?subject=${subject}&body=${body}`;
  }

  confirmMatch() {
    const app = this.application();
    if (!app) return;

    this.applicationService.confirmByStudent(app.id).subscribe({
      next: (updated) => {
        this.application.set(updated);
        this.toast.success('Votre confirmation a ete envoyee. MyStage va suivre le dossier administratif.');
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
}
