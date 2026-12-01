import { Component } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../security/auth.service';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {
  menuExpanded = false;

  constructor(
    public readonly auth: AuthService,
    private readonly router: Router
  ) {}

  toggleMenu(): void {
    this.menuExpanded = !this.menuExpanded;
  }

  logout(): void {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
