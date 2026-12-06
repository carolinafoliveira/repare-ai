import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { API_BASE_URL } from '../core/api';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const isApiRequest = request.url.startsWith(`${API_BASE_URL}/`);
  const isPublicRequest = request.url === `${API_BASE_URL}/auth/login`
    || (request.url === `${API_BASE_URL}/users` && request.method === 'POST');
  const token = inject(AuthService).accessToken;

  if (!isApiRequest || isPublicRequest || !token) {
    return next(request);
  }

  return next(request.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  }));
};
