import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { RegisterSchoolRequest } from '../../../core/models/auth';

@Component({
  selector: 'app-school-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './school-register.html',
  styleUrl: './school-register.css'
})
export class SchoolRegister {
  loading      = false;
  errorMessage = '';
  showPassword = signal(false);

  readonly points = [
    "Vue d'ensemble des étudiants en recherche et en stage",
    'Conventions et documents suivis au même endroit',
    'Livrables et validations du tuteur en temps réel'
  ];

  form: RegisterSchoolRequest = { email: '', password: '', name: '', city: '', contactName: '', phone: '' };

  constructor(
    private authService: AuthService,
    private toast: ToastService,
    private router: Router,
    private seo: SeoService
  ) {
    this.seo.setPage('Espace école — Inscription',
      'Suivez les stages de vos étudiants : candidatures, conventions et livrables au même endroit.');
    if (this.authService.isLoggedIn()) this.router.navigate(['/']);
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';
    this.authService.registerSchool(this.form).subscribe({
      next: () => { this.loading = false; this.toast.success('Compte école créé !'); },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.status === 409 || err.error?.message?.includes('Email')
          ? 'Cet email est déjà utilisé'
          : 'Une erreur est survenue, réessayez';
        this.toast.error(this.errorMessage);
      }
    });
  }
}
