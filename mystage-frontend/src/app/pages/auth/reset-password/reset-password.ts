import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { ToastService } from '../../../core/services/toast';

@Component({
  selector: 'app-reset-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css'
})
export class ResetPassword implements OnInit {
  password     = '';
  confirm      = '';
  token        = '';
  loading      = signal(false);
  done         = signal(false);
  tokenInvalid = signal(false);
  errorMessage = signal('');

  constructor(
    private route: ActivatedRoute,
    private authService: AuthService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.tokenInvalid.set(true);
    } else {
      this.token = token;
    }
  }

  onSubmit() {
    if (this.password !== this.confirm) {
      this.errorMessage.set('Les mots de passe ne correspondent pas.');
      return;
    }
    if (this.password.length < 8) {
      this.errorMessage.set('Le mot de passe doit contenir au moins 8 caractères.');
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.authService.resetPassword(this.token, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.done.set(true);
        this.toast.success('Mot de passe réinitialisé !');
      },
      error: (err) => {
        this.loading.set(false);
        const msg = err.status === 400
          ? 'Ce lien est invalide ou a expiré.'
          : 'Une erreur est survenue.';
        this.errorMessage.set(msg);
        if (err.status === 400) this.tokenInvalid.set(true);
      }
    });
  }
}
