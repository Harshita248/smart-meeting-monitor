import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree } from '@angular/router';

/**
 * Protects routes that require authentication.
 * Phase 2: replace localStorage check with AuthService.isAuthenticated$ observable.
 */
@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private readonly router: Router) {}

  canActivate(): boolean | UrlTree {
    const token = localStorage.getItem('auth_token');
    return token ? true : this.router.createUrlTree(['/login']);
  }
}
