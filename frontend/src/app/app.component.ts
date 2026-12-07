// Coordena a estrutura global e as mensagens durante a navegação.
import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationStart, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';

import { FooterComponent } from '../footer/footer.component';
import { NavbarComponent } from './core/navbar/navbar.component';
import { MessageService } from './core/message.service';
import { AlertComponent } from './shared/alert/alert.component';
import { AuthService } from './security/auth.service';

// Os imports do componente disponibilizam o roteador, o menu, o alerta e o rodapé no template.
@Component({
  selector: 'app-root',
  imports: [
    RouterOutlet,
    NavbarComponent,
    AlertComponent,
    FooterComponent
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Repare Aí';

  // DestroyRef permite encerrar a assinatura dos eventos quando o componente é destruído.
  private readonly destroyRef = inject(DestroyRef);

  constructor(
    router: Router,
    messageService: MessageService,
    public readonly auth: AuthService
  ) {
    // Limpa os alertas da tela anterior quando começa uma navegação.
    router.events.pipe(
      // O filtro seleciona apenas o início da navegação e a assinatura limpa os avisos passados.
      filter((event): event is NavigationStart => event instanceof NavigationStart),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(() => messageService.clear());
  }
}