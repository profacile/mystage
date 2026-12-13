import { Component, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { SchoolService } from '../../../core/services/school';
import { FileUploadService } from '../../../core/services/file-upload';
import { SeoService } from '../../../core/services/seo';
import { InternshipTaskStatus } from '../../../core/models/application';
import {
  ADMIN_STATUS_LABELS,
  APPLICATION_STATUS_LABELS,
  SchoolApplicationDetailResponse
} from '../../../core/models/school';

@Component({
  selector: 'app-school-application-detail',
  imports: [DatePipe, RouterLink],
  templateUrl: './application-detail.html',
  styleUrl: './application-detail.css'
})
export class SchoolApplicationDetail implements OnInit {

  readonly statusLabels = APPLICATION_STATUS_LABELS;
  readonly adminLabels  = ADMIN_STATUS_LABELS;
  readonly taskLabels: Record<InternshipTaskStatus, string> = {
    PLANNED: 'À faire',
    SUBMITTED: 'Soumis, à valider',
    APPROVED: 'Validé',
    CHANGES_REQUESTED: 'Corrections demandées'
  };
  readonly taskClasses: Record<InternshipTaskStatus, string> = {
    PLANNED: 'bg-gray-100 text-gray-600',
    SUBMITTED: 'bg-amber-100 text-amber-700',
    APPROVED: 'bg-green-100 text-green-700',
    CHANGES_REQUESTED: 'bg-red-100 text-red-700'
  };

  detail   = signal<SchoolApplicationDetailResponse | null>(null);
  loading  = signal(true);
  notFound = signal(false);

  constructor(
    private route: ActivatedRoute,
    private schoolService: SchoolService,
    public fileUploadService: FileUploadService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    this.seo.setPage('Suivi de stage');
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.schoolService.getStudentApplication(id).subscribe({
      next: detail => { this.detail.set(detail); this.loading.set(false); },
      error: () => { this.notFound.set(true); this.loading.set(false); }
    });
  }
}
