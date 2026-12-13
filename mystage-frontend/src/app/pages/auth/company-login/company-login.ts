import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { LoginRequest } from '../../../core/models/auth';

@Component({
  selector: 'app-company-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './company-login.html',
  styleUrl: './company-login.css'
})
export class CompanyLogin {
  form: LoginRequest = { email: '', password: '' };
  loading      = false;
  errorMessage = '';
  showPassword = signal(false);

  constructor(
    private authService: AuthService,
    private toast: ToastService,
    private router: Router,
    private seo: SeoService
  ) {
    this.seo.setPage('Espace entreprise — Connexion', 'Connectez-vous à votre espace recruteur StageFacile.');
    if (this.authService.isLoggedIn()) this.router.navigate(['/']);
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';
    this.authService.login(this.form).subscribe({
      next: () => { this.loading = false; this.toast.success('Bienvenue !'); },
      error: (err) => {
        this.loading = false;
        const msg = err.status === 401 ? 'Email ou mot de passe incorrect' : 'Une erreur est survenue';
        this.errorMessage = msg;
        this.toast.error(msg);
      }
    });
  }
}
