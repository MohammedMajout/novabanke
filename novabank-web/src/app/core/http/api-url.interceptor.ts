import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export const apiUrlInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.startsWith('http') || req.url.startsWith('/api')) return next(req);
  const path = req.url.replace(/^\//, '');
  return next(req.clone({ url: `${environment.apiUrl}/${path}` }));
};
