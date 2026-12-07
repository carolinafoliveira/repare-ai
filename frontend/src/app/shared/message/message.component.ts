// Recebe o estado de um controle do Angular para decidir quando mostrar a mensagem.
import { Component, Input } from '@angular/core';
import { NgModel } from '@angular/forms';

@Component({
  selector: 'app-message',
  imports: [],
  templateUrl: './message.component.html',
  styleUrl: './message.component.css'
})
export class MessageComponent {
  // As três entradas indicam o controle, o código de erro e o texto que será exibido.
  @Input({ required: true }) control!: NgModel;
  @Input({ required: true }) error!: string;
  @Input({ required: true }) text!: string;

  // Valida se o erro solicitado está presente e se a pessoa já interagiu com o campo.
  hasError(): boolean {
    return this.control.hasError(this.error) && this.control.touched === true;
  }
}
