import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

import { User } from '../../app/core/model';
import { UserService } from '../../app/users/user.service';

@Component({
  selector: 'app-user-register',
  imports: [
    FormsModule
  ],
  templateUrl: './user-register.component.html',
  styleUrl: './user-register.component.css'
})
export class UserRegisterComponent {

  user = new User();

  genders = [
    { label: 'Masculino', value: 'MASCULINO' },
    { label: 'Feminino', value: 'FEMININO' },
    { label: 'Outro', value: 'OUTRO' },
    { label: 'Prefiro não dizer', value: 'PREFIRO_NAO_DIZER' }
  ];

  profiles = [
    { label: 'Morador', value: 'MORADOR' },
    { label: 'Prestador', value: 'PRESTADOR' }
  ];

  passwordConfirmation = '';
  successMessage = '';
  errorMessages: string[] = [];

  constructor(private readonly userService: UserService) {}

  save(form: NgForm): void {
    this.successMessage = '';
    this.errorMessages = [];

    this.userService.add(this.user)
      .then(userSaved => {
        this.successMessage = `Usuário ${userSaved.name} cadastrado com sucesso!`;
        this.clear(form);
      })
      .catch((error: unknown) => {
        this.errorMessages = this.getErrorMessages(error);
      });
  }

  clear(form: NgForm): void {
    form.resetForm();
    this.user = new User();
    this.passwordConfirmation = '';
  }

  passwordsMatch(): boolean {
    return this.user.password === this.passwordConfirmation;
  }

  private getErrorMessages(error: unknown): string[] {
    if (!(error instanceof HttpErrorResponse)) {
      return ['Erro ao processar serviço remoto. Tente novamente.'];
    }

    const responseError: unknown = error.error;
    if (Array.isArray(responseError)) {
      const messages = responseError
        .map(item => this.getUserMessage(item))
        .filter((message): message is string => message !== null);
      if (messages.length > 0) {
        return messages;
      }
    }

    const message = this.getUserMessage(responseError);
    if (message) {
      return [message];
    }

    return ['Erro ao processar serviço remoto. Tente novamente.'];
  }

  private getUserMessage(value: unknown): string | null {
    if (typeof value !== 'object' || value === null || !('userMessage' in value)) {
      return null;
    }

    const message = value.userMessage;
    return typeof message === 'string' ? message : null;
  }

}