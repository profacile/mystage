import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { LoginRequest } from '../../../core/models/auth';
import { Router } from '@angular/router';

@Component({
  selector: 'app-company-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './company-login.html',
  styleUrl: './company-login.css'
})
export class CompanyLogin {
  form: LoginRequest = { email: '', password: '' };
  loading = false;
  errorMessage = '';

  constructor(
    private authService: AuthService,
    private toast: ToastService,
    private router: Router
  ) {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/']);
    }
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';

    this.authService.login(this.form).subscribe({
      next: () => {
        this.loading = false;
        this.toast.success('Bienvenue !');
      },
      error: (err) => {
        this.loading = false;
        const msg = err.status === 401
          ? 'Email ou mot de passe incorrect'
          : 'Une erreur est survenue';
        this.errorMessage = msg;
        this.toast.error(msg);
      }
    });
  }
}
