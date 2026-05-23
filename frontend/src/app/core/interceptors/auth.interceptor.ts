import { Injectable } from '@angular/core';
import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable } from 'rxjs';

/**
 * Attaches the JWT bearer token (Phase 2) to every outbound API request.
 * The token is read from localStorage and will be replaced by an AuthService
 * observable in Phase 2 when full auth is wired up.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  private static readonly TOKEN_KEY = 'auth_token';

  intercept(
    request: HttpRequest<unknown>,
    next: HttpHandler
  ): Observable<HttpEvent<unknown>> {
    const token = localStorage.getItem(AuthInterceptor.TOKEN_KEY);

    if (token) {
      const authenticated = request.clone({
        setHeaders: { Authorization: `Bearer ${token}` },
      });
      return next.handle(authenticated);
    }

    return next.handle(request);
  }
}
