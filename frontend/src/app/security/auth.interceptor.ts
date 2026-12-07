// Acrescenta o JWT às chamadas protegidas da API.
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { API_BASE_URL } from '../core/api';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  // Limita o envio do token à API e deixa cadastro e login acessíveis sem sessão.
  const isApiRequest = request.url.startsWith(`${API_BASE_URL}/`);
  const isPublicRequest = request.url === `${API_BASE_URL}/auth/login`
    || (request.url === `${API_BASE_URL}/users` && request.method === 'POST');
  const token = inject(AuthService).accessToken;

  // Requisições públicas, externas ou sem token seguem sem a alteração de cabeçalhos.
  if (!isApiRequest || isPublicRequest || !token) {
    return next(request);
  }

  // Clona a requisição para anexar Authorization sem modificar o objeto original.
  return next(request.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  }));
};
