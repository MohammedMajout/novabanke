import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { RoleName } from '../../shared/models/api.models';
import { AuthService } from './auth.service';

export function roleGuard(roles: RoleName[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.isAuthenticated()) return router.createUrlTree(['/login']);
    if (auth.hasAny(...roles)) return true;
    return router.createUrlTree(['/forbidden']);
  };
}
