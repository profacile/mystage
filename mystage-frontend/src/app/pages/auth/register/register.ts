import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';
import { SeoService } from '../../../core/services/seo';
import { RegisterStudentRequest } from '../../../core/models/auth';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {
  email        = '';
  password     = '';
  loading      = false;
  errorMessage = '';
  showPassword = signal(false);

  studentForm: RegisterStudentRequest = { email: '', password: '', firstName: '', lastName: '' };

  constructor(
    private authService: AuthService,
    private toast: ToastService,
    private router: Router,
    private seo: SeoService
  ) {
    this.seo.setPage('Inscription', 'Créez votre compte étudiant et trouvez votre stage en Belgique.');
    if (this.authService.isLoggedIn()) this.router.navigate(['/']);
  }

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';
    this.studentForm.email    = this.email;
    this.studentForm.password = this.password;
    this.authService.registerStudent(this.studentForm).subscribe({
      next: () => { this.loading = false; this.toast.success('Compte créé avec succès !'); },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.status === 409 ? 'Cet email est déjà utilisé' : 'Une erreur est survenue, réessayez';
        this.toast.error(this.errorMessage);
      }
    });
  }
}
