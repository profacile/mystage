import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { InternshipService } from '../../../core/services/internship';
import { AuthService } from '../../../core/services/auth';
import { SeoService } from '../../../core/services/seo';
import { SavedInternshipService } from '../../../core/services/saved-internship';
import { FileUploadService } from '../../../core/services/file-upload';
import {
  INTERNSHIP_TYPE_LABELS,
  InternshipResponse,
  InternshipSearchRequest,
  InternshipType
} from '../../../core/models/internship';
import { PageResponse } from '../../../core/models/user';
import { SECTOR_OPTIONS } from '../../../core/models/sector';
import { JobAlertService } from '../../../core/services/job-alert';
import { ToastService } from '../../../core/services/toast';
import { AlertFrequency, alertLabel } from '../../../core/models/job-alert';
import { MatchScoreService } from '../../../core/services/match-score';
import { MatchScoreResponse, matchClass, matchLabel, matchTooltip } from '../../../core/models/match-score';

@Component({
  selector: 'app-internship-list',
  imports: [RouterLink, FormsModule, DatePipe],
  templateUrl: './internship-list.html',
  styleUrl: './internship-list.css',
  providers: [SavedInternshipService]
})
export class InternshipList implements OnInit {

  internships        = signal<InternshipResponse[]>([]);
  loading            = signal(true);
  currentPage        = signal(0);
  totalPages         = signal(0);
  totalElements      = signal(0);
  pages              = signal<number[]>([]);
  selectedInternship = signal<InternshipResponse | null>(null);
  savedIds           = signal<Set<number>>(new Set());
  sectorOptions      = SECTOR_OPTIONS;
  readonly typeLabels = INTERNSHIP_TYPE_LABELS;
  readonly internshipTypes = Object.keys(INTERNSHIP_TYPE_LABELS) as InternshipType[];

  filters: InternshipSearchRequest = {
    keyword: '', company: '', sector: '', location: '', remote: undefined, page: 0, size: 9
  };

  matchScores = signal<Map<number, MatchScoreResponse>>(new Map());
  readonly matchLabel = matchLabel;
  readonly matchClass = matchClass;
  readonly matchTooltip = matchTooltip;

  alertFrequency: AlertFrequency = 'DAILY';
  alertSaving = signal(false);

  constructor(
    private internshipService: InternshipService,
    private route: ActivatedRoute,
    public authService: AuthService,
    private seo: SeoService,
    private savedService: SavedInternshipService,
    private fileUploadService: FileUploadService,
    private jobAlertService: JobAlertService,
    private matchScoreService: MatchScoreService,
    private toast: ToastService
  ) {}

  /** Enregistre les filtres affichés comme alerte e-mail. */
  createAlert() {
    const f = this.filters;
    this.alertSaving.set(true);
    this.jobAlertService.create({
      keyword: f.keyword || undefined,
      sector: f.sector || undefined,
      location: f.location || undefined,
      remote: f.remote || undefined,
      internshipType: f.internshipType || undefined,
      paidOnly: !!f.paidOnly,
      maxDurationWeeks: f.maxDurationWeeks || undefined,
      frequency: this.alertFrequency
    }).subscribe({
      next: (alert) => {
        this.alertSaving.set(false);
        this.toast.success(`Alerte créée : ${alertLabel(alert, this.typeLabels)}. Gérez-la depuis votre profil.`);
      },
      error: (err) => {
        this.alertSaving.set(false);
        this.toast.error(err.error?.message || 'Impossible de créer l\'alerte');
      }
    });
  }

  ngOnInit() {
    this.seo.setPage('Offres de stage', 'Trouvez votre stage en Belgique : offres académiques, professionnelles et en alternance.');
    this.route.queryParams.subscribe(params => {
      if (params['keyword'])  this.filters.keyword  = params['keyword'];
      if (params['company'])  this.filters.company  = params['company'];
      if (params['location']) this.filters.location = params['location'];
      if (params['sector'])   this.filters.sector   = params['sector'];
      if (params['type'] && params['type'] in INTERNSHIP_TYPE_LABELS) {
        this.filters.internshipType = params['type'] as InternshipType;
      }
      if (params['paid'] === 'true') this.filters.paidOnly = true;
      this.loadInternships();
    });
    if (this.authService.currentRole() === 'STUDENT') {
      this.loadSaved();
    }
  }

  loadSaved() {
    this.savedService.getSaved(0, 100).subscribe({
      next: (res: PageResponse<InternshipResponse>) => {
        const ids = new Set<number>(res.content.map((i: InternshipResponse) => i.id));
        this.savedIds.set(ids);
      }
    });
  }

  toggleSave(id: number, event: Event) {
    event.stopPropagation();
    if (this.savedIds().has(id)) {
      this.savedService.unsave(id).subscribe(() => {
        this.savedIds.update(s => { const n = new Set(s); n.delete(id); return n; });
      });
    } else {
      this.savedService.save(id).subscribe(() => {
        this.savedIds.update(s => new Set(s).add(id));
      });
    }
  }

  /** Score de compatibilité, uniquement pour un étudiant connecté. */
  loadMatchScores(ids: number[]) {
    if (this.authService.currentRole() !== 'STUDENT' || ids.length === 0) return;
    this.matchScoreService.forInternships(ids).subscribe({
      next: scores => this.matchScores.set(new Map(scores.map(s => [s.targetId, s])))
    });
  }

  loadInternships() {
    this.loading.set(true);
    this.internshipService.search(this.filters).subscribe({
      next: (res) => {
        this.internships.set(res.content);
        this.totalPages.set(res.totalPages);
        this.totalElements.set(res.totalElements);
        this.currentPage.set(res.page);
        this.pages.set(Array.from({ length: res.totalPages }, (_, i) => i));
        this.loading.set(false);
        this.loadMatchScores(res.content.map(i => i.id));
      },
      error: () => this.loading.set(false)
    });
  }

  openDetail(internship: InternshipResponse) { this.selectedInternship.set(internship); }
  closeDetail() { this.selectedInternship.set(null); }

  companyLogoUrl(internship: InternshipResponse): string {
    return this.fileUploadService.resolveFileUrl(internship.companyLogoUrl || '');
  }

  applyFilters() { this.filters.page = 0; this.closeDetail(); this.loadInternships(); }
  resetFilters() {
    this.filters = {
      keyword: '', company: '', sector: '', location: '', remote: undefined,
      internshipType: undefined, paidOnly: false, maxDurationWeeks: undefined, page: 0, size: 9
    };
    this.closeDetail(); this.loadInternships();
  }

  goToPage(page: number) {
    if (page < 0 || page >= this.totalPages()) return;
    this.filters.page = page;
    this.closeDetail(); this.loadInternships();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
