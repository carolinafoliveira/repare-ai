// Inicializa o Angular com o componente raiz e os provedores da aplicação.
import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { AppComponent } from './app/app.component';

// O bootstrap conecta o componente raiz aos provedores definidos em app.config.
bootstrapApplication(AppComponent, appConfig)
  // Falhas durante a inicialização são registradas no console do navegador.
  .catch((err) => console.error(err));
