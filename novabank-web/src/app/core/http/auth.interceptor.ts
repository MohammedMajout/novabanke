import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';

export function isAnonymousAuthCall(url: string): boolean {
  return /\/auth\/(login|register|refresh|logout)$/.test(url.split('?')[0]);
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (isAnonymousAuthCall(req.url)) return next(req);
  const auth = inject(AuthService);
  return next(auth.withToken(req));
};
