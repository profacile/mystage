import { HttpErrorResponse } from '@angular/common/http';

export function extractErrorMessage(err: HttpErrorResponse): string {
  // Message backend structuré
  if (err.error?.message) return err.error.message;
  // Tableau de messages (validation)
  if (err.error?.errors) {
    return Object.values(err.error.errors).join(', ');
  }
  // Messages HTTP standard
  switch (err.status) {
    case 400: return 'Données invalides';
    case 401: return 'Session expirée, veuillez vous reconnecter';
    case 403: return 'Accès non autorisé';
    case 404: return 'Ressource introuvable';
    case 409: return 'Conflit — cette action est déjà effectuée';
    case 500: return 'Erreur serveur, réessayez plus tard';
    default:  return 'Une erreur est survenue';
  }
}
