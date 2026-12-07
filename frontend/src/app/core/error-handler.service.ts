// Converte erros HTTP em mensagens para a tela e redireciona ao login quando a sessão expira.
import { HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../security/auth.service';
import { MessageService } from './message.service';

@Injectable({
  providedIn: 'root'
})
export class ErrorHandlerService {
  constructor(
    private readonly messageService: MessageService,
    private readonly auth: AuthService,
    private readonly router: Router
  ) {}

  // Classifica o erro antes de escolher entre mostrar a mensagem ou redirecionar ao login.
  handle(error: unknown): void {
    let messages: string[];

    if (typeof error === 'string') {
      messages = [error];
    } else if (this.isExpiredSession(error)) {
      this.auth.logout();
      void this.router.navigate(['/login']).then(() => {
        this.messageService.error(['Sua sessão expirou. Entre novamente no Repare Aí.']);
      });
      return;
    } else if (error instanceof HttpErrorResponse && error.status >= 400 && error.status <= 499) {
      messages = this.getApiMessages(error);
    } else {
      messages = ['Erro ao processar serviço remoto. Tente novamente.'];
    }

    console.error('Ocorreu um erro', error);
    this.messageService.error(messages);
  }

  // Uma resposta 401 durante o próprio login pode indicar credenciais erradas e segue o tratamento normal.
  private isExpiredSession(error: unknown): error is HttpErrorResponse {
    return error instanceof HttpErrorResponse
      && error.status === 401
      && !error.url?.endsWith('/auth/login');
  }

  // Aceita tanto uma mensagem única da API quanto a lista de erros de validação.
  private getApiMessages(error: HttpErrorResponse): string[] {
    if (Array.isArray(error.error)) {
      const messages = error.error
        .map(item => this.getUserMessage(item))
        .filter((message): message is string => message !== null);
      if (messages.length > 0) {
        return messages;
      }
    }

    const message = this.getUserMessage(error.error);
    return message ? [message] : ['Ocorreu um erro ao processar a sua solicitação'];
  }

  // Confere o formato da resposta antes de acessar a propriedade userMessage.
  private getUserMessage(value: unknown): string | null {
    if (typeof value !== 'object' || value === null || !('userMessage' in value)) {
      return null;
    }

    return typeof value.userMessage === 'string' ? value.userMessage : null;
  }
}
