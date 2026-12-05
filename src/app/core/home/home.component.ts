import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ErrorHandlerService } from '../error-handler.service';
import { User } from '../model';
import { AuthService } from '../../security/auth.service';
import { UserService } from '../../users/user.service';
import { REGISTER_REPAIR_REQUEST, SEARCH_REPAIR_REQUEST } from '../../repair-requests/repair-request.model';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent implements OnInit {
  readonly searchPermission = SEARCH_REPAIR_REQUEST;
  readonly registerPermission = REGISTER_REPAIR_REQUEST;
  user: User | null = null;
  loadingUser = true;

  constructor(
    public readonly auth: AuthService,
    private readonly userService: UserService,
    private readonly errorHandler: ErrorHandlerService
  ) {}

  ngOnInit(): void {
    const userId = this.auth.jwtPayload?.user_id;
    if (userId === undefined) {
      this.loadingUser = false;
      this.auth.logout();
      this.errorHandler.handle('Não foi possível identificar a conta autenticada. Entre novamente.');
      return;
    }

    this.userService.findById(userId)
      .then(user => this.user = user)
      .catch((error: unknown) => this.errorHandler.handle(error))
      .finally(() => this.loadingUser = false);
  }
}
