import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/home/home').then(m => m.Home)
  },
  // ── Auth étudiant ──────────────────────────────────────────────
  {
    path: 'login',
    loadComponent: () => import('./pages/auth/login/login').then(m => m.Login)
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/auth/register/register').then(m => m.Register)
  },
  {
    path: 'forgot-password',
    loadComponent: () => import('./pages/auth/forgot-password/forgot-password').then(m => m.ForgotPassword)
  },
  {
    path: 'reset-password',
    loadComponent: () => import('./pages/auth/reset-password/reset-password').then(m => m.ResetPassword)
  },
  // ── Auth entreprise ────────────────────────────────────────────
  {
    path: 'company/login',
    loadComponent: () => import('./pages/auth/company-login/company-login').then(m => m.CompanyLogin)
  },
  {
    path: 'company/register',
    loadComponent: () => import('./pages/auth/company-register/company-register').then(m => m.CompanyRegister)
  },
  {
    path: '_mystage-admin-access/:token',
    loadComponent: () => import('./pages/auth/admin-register/admin-register').then(m => m.AdminRegister)
  },
  // ── Offres de stage ────────────────────────────────────────────
  {
    path: 'internships',
    loadComponent: () => import('./pages/internships/internship-list/internship-list').then(m => m.InternshipList)
  },
  {
    path: 'internships/:id',
    loadComponent: () => import('./pages/internships/internship-detail/internship-detail').then(m => m.InternshipDetail)
  },
  // ── Étudiant ───────────────────────────────────────────────────
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/student/student-profile/student-profile').then(m => m.StudentProfile)
  },
  {
    path: 'my-applications',
    canActivate: [authGuard, roleGuard(['STUDENT'])],
    loadComponent: () => import('./pages/student/my-applications/my-applications').then(m => m.MyApplications)
  },
  {
    path: 'my-applications/:id',
    canActivate: [authGuard, roleGuard(['STUDENT'])],
    loadComponent: () => import('./pages/student/application-detail/application-detail').then(m => m.ApplicationDetail)
  },
  // ── Entreprise ─────────────────────────────────────────────────
  {
    path: 'company/profile',
    canActivate: [authGuard, roleGuard(['COMPANY'])],
    loadComponent: () => import('./pages/company/company-profile/company-profile').then(m => m.CompanyProfile)
  },
  {
    path: 'company/internships',
    canActivate: [authGuard, roleGuard(['COMPANY'])],
    loadComponent: () => import('./pages/company/internship-manage/internship-manage').then(m => m.InternshipManage)
  },
  {
    path: 'internships/:id/applications',
    canActivate: [authGuard, roleGuard(['COMPANY'])],
    loadComponent: () => import('./pages/company/applications/applications').then(m => m.Applications)
  },
  // ── École ──────────────────────────────────────────────────────
  {
    path: 'school/register',
    loadComponent: () => import('./pages/auth/school-register/school-register').then(m => m.SchoolRegister)
  },
  {
    path: 'school',
    canActivate: [authGuard, roleGuard(['SCHOOL'])],
    loadComponent: () => import('./pages/school/dashboard/dashboard').then(m => m.SchoolDashboard)
  },
  {
    path: 'school/applications/:id',
    canActivate: [authGuard, roleGuard(['SCHOOL'])],
    loadComponent: () => import('./pages/school/application-detail/application-detail').then(m => m.SchoolApplicationDetail)
  },
  // ── Admin ──────────────────────────────────────────────────────
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () => import('./pages/admin/dashboard/dashboard').then(m => m.Dashboard)
  },
  {
    path: 'admin/users',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () => import('./pages/admin/user-list/user-list').then(m => m.UserList)
  },
  {
    path: 'admin/matches',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () => import('./pages/admin/matches/matches').then(m => m.AdminMatches)
  },
  // ── Pages légales ──────────────────────────────────────────────
  {
    path: 'mentions-legales',
    loadComponent: () => import('./pages/legal/mentions-legales/mentions-legales').then(m => m.MentionsLegales)
  },
  {
    path: 'confidentialite',
    loadComponent: () => import('./pages/legal/confidentialite/confidentialite').then(m => m.Confidentialite)
  },
  {
    path: 'cgu',
    loadComponent: () => import('./pages/legal/cgu/cgu').then(m => m.Cgu)
  },
  // ── 404 ────────────────────────────────────────────────────────
  {
    path: '**',
    loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFound)
  }
];
