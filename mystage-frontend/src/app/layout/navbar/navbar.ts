import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { filter, map, startWith } from 'rxjs/operators';
import { AuthService } from '../../core/services/auth';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css'
})
export class Navbar {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly dropdownOpen  = signal(false);
  readonly mobileOpen    = signal(false);

  readonly companySpace = toSignal(
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd),
      map((e: NavigationEnd) => e.urlAfterRedirects.startsWith('/company')),
      startWith(location.pathname.startsWith('/company'))
    ),
    { initialValue: location.pathname.startsWith('/company') }
  );

  constructor() {
    // Ferme le menu mobile à chaque navigation
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd)
    ).subscribe(() => this.mobileOpen.set(false));
  }

  toggleDropdown() { this.dropdownOpen.update(v => !v); }
  closeDropdown()  { this.dropdownOpen.set(false); }
  toggleMobile()   { this.mobileOpen.update(v => !v); }
  closeMobile()    { this.mobileOpen.set(false); }

  logout() {
    this.closeDropdown();
    this.closeMobile();
    this.authService.logout();
  }

  getInitials(): string {
    const name = this.authService.currentName();
    if (!name) return '?';
    return name
      .split(' ')
      .filter(w => w.length > 0)
      .map(w => w.charAt(0).toUpperCase())
      .slice(0, 2)
      .join('');
  }
}
