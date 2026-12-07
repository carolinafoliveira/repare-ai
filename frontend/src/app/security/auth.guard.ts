// Decide se a rota pode abrir com base na sessão e nas permissões declaradas.
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = route => {
  const auth = inject(AuthService);
  const router = inject(Router);

  // Distingue o primeiro acesso de uma sessão que precisa ser renovada.
  // Sessões ausentes voltam ao login. O parâmetro informa ao login se havia um token expirado.
  const sessionExpired = auth.isStoredTokenExpired;
  if (!auth.isAuthenticated) {
    auth.logout();
    return router.createUrlTree(['/login'], {
      queryParams: sessionExpired ? { sessionExpired: true } : undefined
    });
  }

  // O roteador libera a página quando a sessão contém alguma das permissões configuradas.
  const roles: unknown = route.data['roles'];
  // O guard verifica se os identificadores configurados na rota têm o tipo esperado.
  if (Array.isArray(roles)) {
    if (!roles.every((role: unknown) => typeof role === 'string')) {
      return router.createUrlTree(['/not-authorized']);
    }

    // Direciona para acesso negado quando a sessão não tem a permissão necessária.
    if (!auth.hasAnyPermission(roles)) {
      return router.createUrlTree(['/not-authorized']);
    }
  }

  return true;
};
