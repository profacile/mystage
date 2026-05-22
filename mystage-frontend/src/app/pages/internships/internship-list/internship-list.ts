import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { InternshipService } from '../../../core/services/internship';
import { InternshipResponse, InternshipSearchRequest } from '../../../core/models/internship';

@Component({
  selector: 'app-internship-list',
  imports: [RouterLink, FormsModule],
  templateUrl: './internship-list.html',
  styleUrl: './internship-list.css'
})
export class InternshipList implements OnInit {

  internships    = signal<InternshipResponse[]>([]);
  loading        = signal(true);
  currentPage    = signal(0);
  totalPages     = signal(0);
  totalElements  = signal(0);
  pages          = signal<number[]>([]);

  filters: InternshipSearchRequest = {
    keyword: '', sector: '', location: '', remote: undefined, page: 0, size: 9
  };

  constructor(
    private internshipService: InternshipService,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      if (params['keyword'])  this.filters.keyword  = params['keyword'];
      if (params['location']) this.filters.location = params['location'];
      this.loadInternships();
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
      },
      error: () => this.loading.set(false)
    });
  }

  applyFilters() {
    this.filters.page = 0;
    this.loadInternships();
  }

  resetFilters() {
    this.filters = { keyword: '', sector: '', location: '', remote: undefined, page: 0, size: 9 };
    this.loadInternships();
  }

  goToPage(page: number) {
    if (page < 0 || page >= this.totalPages()) return;
    this.filters.page = page;
    this.loadInternships();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
