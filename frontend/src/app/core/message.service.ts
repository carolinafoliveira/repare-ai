// Mantém o estado das mensagens globais de sucesso e erro.
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class MessageService {
  // O tipo define a aparência do alerta e a lista contém o texto que será mostrado.
  type = 'success';
  messages: string[] = [];

  // Armazena uma mensagem de confirmação.
  success(message: string): void {
    this.type = 'success';
    this.messages = [message];
  }

  // Aceita uma lista de problemas para mostrar de uma vez.
  error(messages: string[]): void {
    this.type = 'danger';
    this.messages = messages;
  }

  // Esvazia o texto ao dispensar um alerta ou iniciar outra navegação.
  clear(): void {
    this.messages = [];
  }
}
