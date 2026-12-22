import { Injectable, signal } from '@angular/core';
import { TokenResponse } from '../../shared/models/api.models';

const REFRESH_KEY = 'novabank.refreshToken';

@Injectable({ providedIn: 'root' })
export class TokenStore {
  private readonly access = signal<string | null>(null);

  /** Jeton d'accès en mémoire uniquement. Le refresh token reste dans sessionStorage. */
  readonly accessToken = this.access.asReadonly();

  save(tokens: TokenResponse): void {
    this.access.set(tokens.accessToken);
    sessionStorage.setItem(REFRESH_KEY, tokens.refreshToken);
  }

  clear(): void {
    this.access.set(null);
    sessionStorage.removeItem(REFRESH_KEY);
  }

  refreshToken(): string | null {
    return sessionStorage.getItem(REFRESH_KEY);
  }
}
