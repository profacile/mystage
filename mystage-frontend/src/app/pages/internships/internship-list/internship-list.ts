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
import { InternshipResponse, InternshipSearchRequest } from '../../../core/models/internship';
import { PageResponse } from '../../../core/models/user';
import { SECTOR_OPTIONS } from '../../../core/models/sector';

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

  filters: InternshipSearchRequest = {
    keyword: '', company: '', sector: '', location: '', remote: undefined, page: 0, size: 9
  };

  constructor(
    private internshipService: InternshipService,
    private route: ActivatedRoute,
    public authService: AuthService,
    private seo: SeoService,
    private savedService: SavedInternshipService,
    private fileUploadService: FileUploadService
  ) {}

  ngOnInit() {
    this.seo.setPage('Offres de stage', 'Trouvez votre stage idéal parmi 200+ offres en Belgique.');
    this.route.queryParams.subscribe(params => {
      if (params['keyword'])  this.filters.keyword  = params['keyword'];
      if (params['company'])  this.filters.company  = params['company'];
      if (params['location']) this.filters.location = params['location'];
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
    this.filters = { keyword: '', company: '', sector: '', location: '', remote: undefined, page: 0, size: 9 };
    this.closeDetail(); this.loadInternships();
  }

  goToPage(page: number) {
    if (page < 0 || page >= this.totalPages()) return;
    this.filters.page = page;
    this.closeDetail(); this.loadInternships();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
