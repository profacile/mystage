import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CompanyService } from '../../../core/services/company';
import { FileUploadService } from '../../../core/services/file-upload';
import { SeoService } from '../../../core/services/seo';
import { CompanyResponse, UpdateCompanyRequest } from '../../../core/models/company';

@Component({
  selector: 'app-company-profile',
  imports: [FormsModule, RouterLink],
  templateUrl: './company-profile.html',
  styleUrl: './company-profile.css'
})
export class CompanyProfile implements OnInit {

  profile = signal<CompanyResponse | null>(null);
  loading = signal(true);
  editing = signal(false);
  saving = signal(false);
  uploadingLogo = signal(false);
  successMessage = signal('');
  errorMessage = signal('');
  form: UpdateCompanyRequest = {};

  constructor(
    private companyService: CompanyService,
    public fileUploadService: FileUploadService,
    private seo: SeoService
  ) {}

  ngOnInit() {
    this.seo.setPage('Mon profil entreprise');
    this.companyService.getMyProfile().subscribe({
      next: (res) => {
        this.profile.set(res);
        this.initForm(res);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  toggleEdit() {
    const p = this.profile();
    if (!this.editing() && p) this.initForm(p);
    this.editing.update(v => !v);
    this.successMessage.set('');
    this.errorMessage.set('');
  }

  initForm(p: CompanyResponse) {
    this.form = {
      name: p.name,
      sector: p.sector,
      size: p.size,
      description: p.description,
      website: p.website,
      logoUrl: p.logoUrl
    };
  }

  saveProfile() {
    this.saving.set(true);
    this.companyService.updateProfile(this.form).subscribe({
      next: (res) => {
        this.profile.set(res);
        this.saving.set(false);
        this.editing.set(false);
        this.successMessage.set('Profil mis a jour !');
      },
      error: () => this.saving.set(false)
    });
  }

  onLogoSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type)) {
      this.errorMessage.set('Seules les images PNG, JPG ou WebP sont acceptees.');
      input.value = '';
      return;
    }

    if (file.size > 2 * 1024 * 1024) {
      this.errorMessage.set('Le logo ne peut pas depasser 2 MB.');
      input.value = '';
      return;
    }

    this.errorMessage.set('');
    this.uploadingLogo.set(true);
    this.fileUploadService.uploadImage(file).subscribe({
      next: ({ url }) => {
        this.form.logoUrl = url;
        this.uploadingLogo.set(false);
        input.value = '';
      },
      error: () => {
        this.errorMessage.set("Impossible d'uploader le logo.");
        this.uploadingLogo.set(false);
        input.value = '';
      }
    });
  }

  removeLogo() {
    this.form.logoUrl = '';
    this.errorMessage.set('');
  }

  logoPreviewUrl(): string {
    return this.fileUploadService.resolveFileUrl(this.form.logoUrl || this.profile()?.logoUrl || '');
  }
}
