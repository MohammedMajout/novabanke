import { HttpInterceptorFn } from '@angular/common/http';
import { IDEMPOTENCY_KEY } from './http-context';

export const idempotencyInterceptor: HttpInterceptorFn = (req, next) => {
  const key = req.context.get(IDEMPOTENCY_KEY);
  if (!key) return next(req);
  return next(req.clone({ setHeaders: { 'Idempotency-Key': key } }));
};
