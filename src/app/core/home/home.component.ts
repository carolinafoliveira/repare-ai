import { Component, OnInit } from '@angular/core';

import { ErrorHandlerService } from '../error-handler.service';
import { User } from '../model';
import { AuthService } from '../../security/auth.service';
import { UserService } from '../../users/user.service';

@Component({
  selector: 'app-home',
  imports: [],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent implements OnInit {
  user: User | null = null;

  constructor(
    public readonly auth: AuthService,
    private readonly userService: UserService,
    private readonly errorHandler: ErrorHandlerService
  ) {}

  ngOnInit(): void {
    const userId = this.auth.jwtPayload?.user_id;
    if (userId === undefined) {
      this.auth.logout();
      this.errorHandler.handle('Não foi possível identificar a conta autenticada. Entre novamente.');
      return;
    }

    this.userService.findById(userId)
      .then(user => this.user = user)
      .catch((error: unknown) => this.errorHandler.handle(error));
  }
}
