import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { InternshipService } from '../../../core/services/internship';
import { ApplicationService } from '../../../core/services/application';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { FileUploadService } from '../../../core/services/file-upload';
import { SeoService } from '../../../core/services/seo';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { INTERNSHIP_TYPE_LABELS, InternshipResponse } from '../../../core/models/internship';
import { ApplyRequest } from '../../../core/models/application';

@Component({
  selector: 'app-internship-detail',
  imports: [RouterLink, FormsModule, DatePipe],
  templateUrl: './internship-detail.html',
  styleUrl: './internship-detail.css'
})
export class InternshipDetail implements OnInit {

  readonly typeLabels = INTERNSHIP_TYPE_LABELS;
  internship   = signal<InternshipResponse | null>(null);
  loading      = signal(true);
  applying     = signal(false);
  applied      = signal(false);
  errorMessage = signal('');
  cvUploading  = signal(false);
  cvFileName   = signal('');

  applyForm: ApplyRequest = { coverLetter: '', cvUrl: '' };

  constructor(
    private route: ActivatedRoute,
    private internshipService: InternshipService,
    private applicationService: ApplicationService,
    public authService: AuthService,
    private toast: ToastService,
    private fileUploadService: FileUploadService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.internshipService.getById(id).subscribe({
      next: (res) => {
        this.internship.set(res);
        this.seo.setInternship(res.title, res.companyName, res.location);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
    if (this.authService.currentRole() === 'STUDENT') {
      this.applicationService.getMyApplications().subscribe({
        next: (res) => {
          const alreadyApplied = res.content.some(a => a.internshipId === id);
          if (alreadyApplied) this.applied.set(true);
        }
      });
    }
  }

  onCvSelected(event: Event) {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    if (file.type !== 'application/pdf') { this.toast.error('Seuls les fichiers PDF sont acceptés'); return; }
    if (file.size > 5 * 1024 * 1024) { this.toast.error('Le fichier ne doit pas dépasser 5MB'); return; }
    this.cvUploading.set(true);
    this.fileUploadService.uploadPdf(file).subscribe({
      next: (res) => { this.applyForm.cvUrl = res.url; this.cvFileName.set(file.name); this.cvUploading.set(false); this.toast.success('CV uploadé !'); },
      error: () => this.cvUploading.set(false)
    });
  }

  removeCv() { this.applyForm.cvUrl = ''; this.cvFileName.set(''); }

  companyLogoUrl(): string {
    return this.fileUploadService.resolveFileUrl(this.internship()?.companyLogoUrl || '');
  }

  apply() {
    const i = this.internship();
    if (!i) return;
    this.applying.set(true);
    this.errorMessage.set('');
    this.applicationService.apply(i.id, this.applyForm).subscribe({
      next: () => { this.applying.set(false); this.applied.set(true); this.toast.success('Candidature envoyée ! Bonne chance 🎉'); },
      error: (err) => { this.applying.set(false); this.errorMessage.set(extractErrorMessage(err)); }
    });
  }
}
