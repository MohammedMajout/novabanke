import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { messageFrom } from '../messages/error-messages';
import { ToastService } from '../messages/toast.service';
import { SKIP_ERROR_TOAST } from './http-context';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      const skip = req.context.get(SKIP_ERROR_TOAST);
      if (!skip && err.status !== 401) toast.error(messageFrom(err));
      return throwError(() => err);
    }),
  );
};
