// Coordena o envio das credenciais, o retorno ao painel e a saída.
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { ErrorHandlerService } from '../../core/error-handler.service';
import { MessageService } from '../../core/message.service';
import { MessageComponent } from '../../shared/message/message.component';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-login-form',
  imports: [
    FormsModule,
    RouterLink,
    MessageComponent
  ],
  templateUrl: './login-form.component.html',
  styleUrl: './login-form.component.css'
})
export class LoginFormComponent {
  // As propriedades recebem os valores digitados e controlam se o texto da senha está visível.
  email = '';
  password = '';
  passwordVisible = false;

  constructor(
    public readonly authService: AuthService,
    private readonly errorHandler: ErrorHandlerService,
    private readonly messageService: MessageService,
    private readonly router: Router,
    route: ActivatedRoute
  ) {
    if (route.snapshot.queryParamMap.get('sessionExpired') === 'true') {
      this.messageService.error(['Sua sessão expirou. Entre novamente no Repare Aí.']);
    }
  }

  // Limpa mensagens anteriores e inicia o login com as credenciais atuais.
  login(): void {
    this.messageService.clear();
    this.authService.login(this.email, this.password)
      // Em caso de sucesso, limpa a senha e navega ao painel.
      .then(() => {
        this.password = '';
        this.messageService.clear();
        void this.router.navigate(['/home']);
      })
      // Em caso de falha, limpa e mascara a senha antes de apresentar o erro.
      .catch((error: unknown) => {
        this.password = '';
        this.passwordVisible = false;
        this.errorHandler.handle(error);
      });
  }

  // Encerra a sessão e redefine os valores exibidos no formulário.
  logout(): void {
    this.authService.logout();
    this.password = '';
    this.passwordVisible = false;
    this.messageService.success('Você saiu da sua conta.');
  }
}
