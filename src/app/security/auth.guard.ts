import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = route => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const sessionExpired = auth.isStoredTokenExpired;
  if (!auth.isAuthenticated) {
    auth.logout();
    return router.createUrlTree(['/login'], {
      queryParams: sessionExpired ? { sessionExpired: true } : undefined
    });
  }

  const roles: unknown = route.data['roles'];
  if (Array.isArray(roles)) {
    if (!roles.every((role: unknown) => typeof role === 'string')) {
      return router.createUrlTree(['/not-authorized']);
    }

    if (!auth.hasAnyPermission(roles)) {
      return router.createUrlTree(['/not-authorized']);
    }
  }

  return true;
};
