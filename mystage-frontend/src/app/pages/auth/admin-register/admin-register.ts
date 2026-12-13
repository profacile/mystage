import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { RegisterAdminRequest } from '../../../core/models/auth';

@Component({
  selector: 'app-admin-register',
  imports: [FormsModule],
  templateUrl: './admin-register.html',
  styleUrl: './admin-register.css'
})
export class AdminRegister {

  form: RegisterAdminRequest = {
    setupToken: '',
    email: '',
    password: '',
    name: 'Administrateur StageFacile'
  };

  loading = false;
  errorMessage = '';
  showPassword = signal(false);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private toast: ToastService,
    private seo: SeoService
  ) {
    this.seo.setPage('Acces administrateur');
    this.form.setupToken = this.route.snapshot.paramMap.get('token') || '';

    if (!this.form.setupToken) {
      this.router.navigate(['/']);
    }
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';

    this.authService.registerAdmin(this.form).subscribe({
      next: () => {
        this.loading = false;
        this.toast.success('Compte administrateur cree.');
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message
          || err.error?.errors?.email
          || 'Impossible de creer le compte administrateur.';
        this.toast.error(this.errorMessage);
      }
    });
  }
}
