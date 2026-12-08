// Gerencia os dados do formulário, a confirmação da senha e o cadastro.
import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { User } from '../../app/core/model';
import { UserService } from '../../app/users/user.service';
import { ErrorHandlerService } from '../../app/core/error-handler.service';
import { MessageService } from '../../app/core/message.service';
import { MessageComponent } from '../../app/shared/message/message.component';

@Component({
  selector: 'app-user-register',
  imports: [
    FormsModule,
    RouterLink,
    MessageComponent
  ],
  templateUrl: './user-register.component.html',
  styleUrl: './user-register.component.css'
})
export class UserRegisterComponent {

  // O objeto user recebe os campos vinculados pelo ngModel.
  user = new User();

  // Os rótulos aparecem no formulário e os códigos correspondem aos valores aceitos pelo Java.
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

  // A confirmação serve à comparação local. O estado saving indica que existe um envio em andamento.
  passwordConfirmation = '';
  passwordVisible = false;
  confirmationVisible = false;
  saving = false;

  constructor(
    private readonly userService: UserService,
    private readonly errorHandler: ErrorHandlerService,
    private readonly messageService: MessageService,
    private readonly router: Router
  ) {}

  // O envio confere a validade, a confirmação da senha e se já há outra operação em andamento.
  save(form: NgForm): void {
    if (this.saving) {
      return;
    }
    if (form.invalid || !this.passwordsMatch()) {
      form.control.markAllAsTouched();
      return;
    }

    // O formulário entra em estado de envio até o serviço resolver ou rejeitar o cadastro.
    this.saving = true;
    this.userService.add(this.user)
      .then(async () => {
        await this.router.navigate(['/login']);
        this.messageService.success('Usuário cadastrado com sucesso! Faça o login.');
      })
      .catch((error: unknown) => this.errorHandler.handle(error))
      .finally(() => this.saving = false);
  }

  // Compara a confirmação digitada com a senha no modelo.
  passwordsMatch(): boolean {
    return this.user.password === this.passwordConfirmation;
  }
}
