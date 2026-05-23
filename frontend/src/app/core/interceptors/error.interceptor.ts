import { Injectable } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, throwError, timer } from 'rxjs';
import { catchError, mergeMap, retry } from 'rxjs/operators';

/**
 * Centralised HTTP error handler:
 *  - Retries transient network errors (status 0) and 503 once
 *  - Clears auth token and redirects on 401
 *  - Surfaces other errors without leaking internals
 */
@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
  private static readonly MAX_RETRIES = 1;
  private static readonly RETRY_DELAY_MS = 1000;
  private static readonly RETRYABLE = new Set([0, 503]);

  intercept(
    request: HttpRequest<unknown>,
    next: HttpHandler
  ): Observable<HttpEvent<unknown>> {
    return next.handle(request).pipe(
      retry({
        count: ErrorInterceptor.MAX_RETRIES,
        delay: (error: HttpErrorResponse, retryCount: number) => {
          if (ErrorInterceptor.RETRYABLE.has(error.status)) {
            return timer(ErrorInterceptor.RETRY_DELAY_MS * retryCount);
          }
          return throwError(() => error);
        },
      }),
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          localStorage.removeItem('auth_token');
          // Defer redirect to avoid mid-request navigation
          setTimeout(() => (window.location.href = '/login'), 0);
        }
        return throwError(() => error);
      })
    );
  }
}
