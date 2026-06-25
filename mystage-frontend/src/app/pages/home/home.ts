import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { InternshipService } from '../../core/services/internship';
import { AuthService } from '../../core/services/auth';
import { SeoService } from '../../core/services/seo';
import { FileUploadService } from '../../core/services/file-upload';
import { InternshipResponse } from '../../core/models/internship';

@Component({
  selector: 'app-home',
  imports: [RouterLink, FormsModule],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home implements OnInit {

  internships = signal<InternshipResponse[]>([]);
  loading     = signal(true);
  keyword     = '';
  company     = '';
  location    = '';

  constructor(
    private internshipService: InternshipService,
    private router: Router,
    public authService: AuthService,
    private seo: SeoService,
    private fileUploadService: FileUploadService
  ) {}

  ngOnInit() {
    this.seo.setDefault();

    this.internshipService.search({ page: 0, size: 6 }).subscribe({
      next: (res) => {
        this.internships.set(res.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  search() {
    this.router.navigate(['/internships'], {
      queryParams: {
        keyword:  this.keyword  || null,
        company:  this.company  || null,
        location: this.location || null
      }
    });
  }

  companyLogoUrl(internship: InternshipResponse): string {
    return this.fileUploadService.resolveFileUrl(internship.companyLogoUrl || '');
  }
}
