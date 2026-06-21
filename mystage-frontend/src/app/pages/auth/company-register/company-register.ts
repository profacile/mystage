import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { RegisterCompanyRequest } from '../../../core/models/auth';

@Component({
  selector: 'app-company-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './company-register.html',
  styleUrl: './company-register.css'
})
export class CompanyRegister {
  email        = '';
  password     = '';
  loading      = false;
  errorMessage = '';
  showPassword = signal(false);

  companyForm: RegisterCompanyRequest = { email: '', password: '', name: '' };

  constructor(
    private authService: AuthService,
    private toast: ToastService,
    private router: Router,
    private seo: SeoService
  ) {
    this.seo.setPage('Espace entreprise — Inscription', 'Créez votre compte recruteur et publiez vos offres de stage en Belgique.');
    if (this.authService.isLoggedIn()) this.router.navigate(['/']);
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';
    this.companyForm.email    = this.email;
    this.companyForm.password = this.password;
    this.authService.registerCompany(this.companyForm).subscribe({
      next: () => { this.loading = false; this.toast.success('Compte entreprise créé !'); },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.status === 409 ? 'Cet email est déjà utilisé' : 'Une erreur est survenue, réessayez';
        this.toast.error(this.errorMessage);
      }
    });
  }
}
