import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CompanyService } from '../../../core/services/company';
import { SeoService } from '../../../core/services/seo';
import { CompanyResponse, UpdateCompanyRequest } from '../../../core/models/company';

@Component({
  selector: 'app-company-profile',
  imports: [FormsModule, RouterLink],
  templateUrl: './company-profile.html',
  styleUrl: './company-profile.css'
})
export class CompanyProfile implements OnInit {

  profile        = signal<CompanyResponse | null>(null);
  loading        = signal(true);
  editing        = signal(false);
  saving         = signal(false);
  successMessage = signal('');
  form: UpdateCompanyRequest = {};

  constructor(
    private companyService: CompanyService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    this.seo.setPage('Mon profil entreprise');
    this.companyService.getMyProfile().subscribe({
      next: (res) => { this.profile.set(res); this.initForm(res); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  toggleEdit() {
    const p = this.profile();
    if (!this.editing() && p) this.initForm(p);
    this.editing.update(v => !v);
    this.successMessage.set('');
  }

  initForm(p: CompanyResponse) {
    this.form = { name: p.name, sector: p.sector, size: p.size, description: p.description, website: p.website, logoUrl: p.logoUrl };
  }

  saveProfile() {
    this.saving.set(true);
    this.companyService.updateProfile(this.form).subscribe({
      next: (res) => { this.profile.set(res); this.saving.set(false); this.editing.set(false); this.successMessage.set('Profil mis à jour !'); },
      error: () => this.saving.set(false)
    });
  }
}
