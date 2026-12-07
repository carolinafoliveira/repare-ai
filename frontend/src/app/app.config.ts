// Registra o roteador, o cliente HTTP e o interceptor de autenticação para toda a aplicação.
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { ApplicationConfig, LOCALE_ID, provideZoneChangeDetection } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { authInterceptor } from './security/auth.interceptor';

// Registra os dados regionais usados na formatação.
registerLocaleData(localePt);

export const appConfig: ApplicationConfig = {
  providers: [
    // Agrupa eventos da interface na detecção de mudanças.
    provideZoneChangeDetection({ eventCoalescing: true }),
    // Configura a navegação e garante que o HttpClient use o interceptor.
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    { provide: LOCALE_ID, useValue: 'pt-BR' }
  ]
};
