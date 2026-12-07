// Expõe as mensagens globais para o template de alertas.
import { Component } from '@angular/core';

import { MessageService } from '../../core/message.service';

// Os metadados associam o seletor app-alert ao template reutilizável.
@Component({
  selector: 'app-alert',
  imports: [],
  templateUrl: './alert.component.html',
  styleUrl: './alert.component.css'
})
export class AlertComponent {
  // O serviço é público para que o template leia as mensagens e possa mandá-las limpar.
  constructor(public readonly messageService: MessageService) {}
}
