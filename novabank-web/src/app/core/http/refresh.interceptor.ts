import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { isAnonymousAuthCall } from './auth.interceptor';

export const refreshInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status !== 401 || isAnonymousAuthCall(req.url)) {
        return throwError(() => err);
      }
      if (!auth.hasRefreshToken()) {
        auth.logout(true);
        return throwError(() => err);
      }
      return auth.refreshOnce().pipe(
        catchError((refreshErr) => {
          auth.logout(true);
          return throwError(() => refreshErr);
        }),
        switchMap(() => next(auth.withToken(req))),
      );
    }),
  );
};
