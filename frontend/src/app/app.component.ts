import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationStart, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';

import { FooterComponent } from '../footer/footer.component';
import { NavbarComponent } from './core/navbar/navbar.component';
import { MessageService } from './core/message.service';
import { AlertComponent } from './shared/alert/alert.component';
import { AuthService } from './security/auth.service';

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

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    router: Router,
    messageService: MessageService,
    public readonly auth: AuthService
  ) {
    router.events.pipe(
      filter((event): event is NavigationStart => event instanceof NavigationStart),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(() => messageService.clear());
  }
}