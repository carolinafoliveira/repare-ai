import { Component } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { REGISTER_REPAIR_REQUEST, SEARCH_REPAIR_REQUEST } from '../../repair-requests/repair-request.model';
import { AuthService } from '../../security/auth.service';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {
  readonly searchPermission = SEARCH_REPAIR_REQUEST;
  readonly registerPermission = REGISTER_REPAIR_REQUEST;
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
