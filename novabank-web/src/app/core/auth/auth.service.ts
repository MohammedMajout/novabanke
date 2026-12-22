import { HttpClient, HttpRequest } from '@angular/common/http';
import { Injectable, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, of, shareReplay, tap, throwError, firstValueFrom } from 'rxjs';
import { RoleName, TokenResponse, User } from '../../shared/models/api.models';
import { requestContext } from '../http/http-context';
import { Session, hasRole, readSession } from './session';
import { TokenStore } from './token.store';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly store = inject(TokenStore);
  private readonly router = inject(Router);
  private refresh$: Observable<TokenResponse> | null = null;

  readonly session = computed<Session | null>(() => {
    const token = this.store.accessToken();
    return token ? readSession(token) : null;
  });

  isAuthenticated(): boolean {
    return this.session() !== null;
  }

  hasRole(role: RoleName): boolean {
    return hasRole(this.session()?.roles ?? [], role);
  }

  hasAny(...roles: RoleName[]): boolean {
    return roles.some((role) => this.hasRole(role));
  }

  needsProfile(): boolean {
    const session = this.session();
    return !!session && hasRole(session.roles, 'CLIENT') && session.customerId == null;
  }

  homeRoute(): string {
    if (this.hasRole('CLIENT')) {
      return this.needsProfile() ? '/app/profile' : '/app/dashboard';
    }
    if (this.hasRole('ADVISOR')) return '/staff/customers';
    if (this.hasRole('RISK_ANALYST')) return '/risk/transfers';
    if (this.hasRole('AUDITOR')) return '/audit/logs';
    if (this.hasRole('ADMIN')) return '/admin/users';
    return '/login';
  }

  hasRefreshToken(): boolean {
    return !!this.store.refreshToken();
  }

  login(username: string, password: string): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>('auth/login', { username, password }, { context: requestContext({ skipToast: true }) })
      .pipe(tap((tokens) => this.store.save(tokens)));
  }

  register(body: { username: string; email: string; password: string }): Observable<User> {
    return this.http.post<User>('auth/register', body, { context: requestContext({ skipToast: true }) });
  }

  refreshOnce(): Observable<TokenResponse> {
    if (!this.refresh$) {
      const refreshToken = this.store.refreshToken();
      if (!refreshToken) {
        return throwError(() => new Error('Session absente'));
      }
      this.refresh$ = this.http
        .post<TokenResponse>('auth/refresh', { refreshToken }, { context: requestContext({ skipToast: true }) })
        .pipe(
          tap((tokens) => this.store.save(tokens)),
          finalize(() => {
            this.refresh$ = null;
          }),
          shareReplay({ bufferSize: 1, refCount: true }),
        );
    }
    return this.refresh$;
  }

  restore(): Promise<void> {
    if (!this.store.refreshToken()) return Promise.resolve();
    return firstValueFrom(
      this.refreshOnce().pipe(
        catchError(() => {
          this.store.clear();
          return of(null);
        }),
      ),
    ).then(() => undefined);
  }

  withToken(req: HttpRequest<unknown>): HttpRequest<unknown> {
    const token = this.store.accessToken();
    if (!token) return req;
    return req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }

  logout(sessionExpired = false): void {
    const refreshToken = this.store.refreshToken();
    this.store.clear();
    if (refreshToken && !sessionExpired) {
      this.http
        .post('auth/logout', { refreshToken }, { context: requestContext({ skipToast: true }) })
        .subscribe({ error: () => undefined });
    }
    void this.router.navigate(['/login'], sessionExpired ? { queryParams: { expired: '1' } } : undefined);
  }

  logoutAll(): void {
    this.http.post('auth/logout-all', {}, { context: requestContext({ skipToast: true }) }).subscribe({
      next: () => this.logout(true),
      error: () => this.logout(true),
    });
  }
}
