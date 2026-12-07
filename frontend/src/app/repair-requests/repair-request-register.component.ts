// Coordena o formulário, as validações locais e o envio de novos pedidos.
import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { ErrorHandlerService } from '../core/error-handler.service';
import { MessageService } from '../core/message.service';
import { AuthService } from '../security/auth.service';
import { MessageComponent } from '../shared/message/message.component';
import { REPAIR_CATEGORIES, SEARCH_REPAIR_REQUEST, RepairRequestInput } from './repair-request.model';
import { RepairRequestService } from './repair-request.service';

@Component({
  selector: 'app-repair-request-register',
  imports: [FormsModule, RouterLink, MessageComponent],
  templateUrl: './repair-request-register.component.html',
  styleUrl: './repair-request-register.component.css'
})
export class RepairRequestRegisterComponent {
  // A lista de categorias alimenta as opções e request guarda os campos como estão no formulário.
  readonly categories = REPAIR_CATEGORIES;
  readonly request: RepairRequestInput = { itemName: '', category: '', description: '' };
  saving = false;

  // Arquivos selecionados na página e nomes exibidos no formulário.
  selectedFiles: File[] = [];
  fileNames = '';
  photoError = '';

  // Confere os limites antes de enviar a seleção para a API.
  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    // Copia os arquivos selecionados para um array e limpa o erro da seleção anterior.
    this.selectedFiles = input.files ? Array.from(input.files) : [];
    this.photoError = '';
    if (this.selectedFiles.length > 5) {
      this.photoError = 'Selecione até 5 fotos.';
    } else if (this.selectedFiles.some(file => file.size === 0 || file.size > 2 * 1024 * 1024)) {
      this.photoError = 'Cada foto precisa conter uma imagem e ter até 2 MB.';
    }
    // Os nomes são unidos para apresentar a seleção feita pela pessoa.
    this.fileNames = this.selectedFiles.map(file => file.name).join(', ');
  }

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private readonly repairRequests: RepairRequestService,
    private readonly errorHandler: ErrorHandlerService,
    private readonly messageService: MessageService,
    private readonly auth: AuthService,
    private readonly router: Router
  ) { }

  // Usa a lista como destino quando a conta tem permissão de consulta.
  get returnTo(): string {
    return this.auth.hasPermission(SEARCH_REPAIR_REQUEST) ? '/repair-requests' : '/home';
  }

  // Evita envios repetidos e aguarda a resposta da API antes de confirmar o cadastro.
  save(form: NgForm): void {
    if (this.saving || form.invalid || this.photoError) {
      return;
    }

    // Remove espaços nas extremidades do texto antes de construir o objeto enviado.
    const itemName = this.request.itemName.trim();
    const description = this.request.description.trim();

    this.saving = true;
    this.messageService.clear();
    const input = { itemName, category: this.request.category, description };
    // Envia as fotos no mesmo cadastro para que fiquem vinculadas à solicitação.
    const submission = this.selectedFiles.length
      ? this.repairRequests.add(input, this.selectedFiles)
      : this.repairRequests.add(input);
    submission.pipe(
      // finalize libera o formulário tanto após sucesso quanto após erro. A assinatura é encerrada ao destruir o componente.
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving = false)
    ).subscribe({
      // A confirmação é publicada depois de navegar, pois o componente raiz limpa os alertas ao iniciar a navegação.
      next: () => {
        void this.router.navigate([this.returnTo]).then(() => {
          this.messageService.success('Solicitação de conserto cadastrada com sucesso!');
        });
      },
      error: (error: unknown) => this.errorHandler.handle(error)
    });
  }
}
