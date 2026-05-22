import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth';
import { ToastService } from '../services/toast';
import { extractErrorMessage } from '../utils/error.utils';

// Erreurs silencieuses — gérées par les composants eux-mêmes
const SILENT_URLS = [
  '/api/v1/auth/login',
  '/api/v1/auth/register'
];

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const toast       = inject(ToastService);
  const token       = authService.getToken();

  const cloned = token
    ? req.clone({ headers: req.headers.set('Authorization', `Bearer ${token}`) })
    : req;

  return next(cloned).pipe(
    catchError((err: HttpErrorResponse) => {
      // 401 → déconnexion automatique
      if (err.status === 401 && authService.isLoggedIn()) {
        authService.logout();
        toast.error('Session expirée, veuillez vous reconnecter');
        return throwError(() => err);
      }

      // Routes silencieuses → les composants gèrent eux-mêmes
      const isSilent = SILENT_URLS.some(url => req.url.includes(url));
      if (!isSilent) {
        toast.error(extractErrorMessage(err));
      }

      return throwError(() => err);
    })
  );
};
