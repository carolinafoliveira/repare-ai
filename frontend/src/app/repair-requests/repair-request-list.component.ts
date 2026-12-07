// Controla a busca, os filtros e a abertura de fotos de cada solicitação.
import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { ErrorHandlerService } from '../core/error-handler.service';
import { AuthService } from '../security/auth.service';
import {
  REPAIR_CATEGORIES, REGISTER_REPAIR_REQUEST, RepairCategory, RepairRequest, RepairRequestFilter
} from './repair-request.model';
import { RepairRequestService } from './repair-request.service';

@Component({
  selector: 'app-repair-request-list',
  imports: [FormsModule, RouterLink],
  templateUrl: './repair-request-list.component.html',
  styleUrl: './repair-request-list.component.css'
})
export class RepairRequestListComponent implements OnInit {
  // Expõe as categorias e a permissão de cadastro para o template.
  readonly categories = REPAIR_CATEGORIES;
  readonly registerPermission = REGISTER_REPAIR_REQUEST;

  // Os estados distinguem uma consulta em andamento, uma resposta vazia e uma falha de consulta.
  filter: RepairRequestFilter = { category: '', initialDate: '', finalDate: '' };
  requests: RepairRequest[] | null = null;
  loading = false;
  filtersApplied = false;
  openRequest: RepairRequest | null = null;
  photos: string[] | null = null;
  loadingPhotos = false;

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    public readonly auth: AuthService,
    private readonly repairRequests: RepairRequestService,
    private readonly errorHandler: ErrorHandlerService
  ) {}

  // Faz a primeira busca ao abrir a tela, usando filtros vazios.
  ngOnInit(): void {
    this.search();
  }

  // Detecta um intervalo invertido antes de consultar a API.
  get invalidPeriod(): boolean {
    const { initialDate, finalDate } = this.filter;
    return Boolean(initialDate && finalDate && initialDate > finalDate);
  }

  // Limpa o resultado anterior e o painel de fotos antes de enviar os filtros.
  search(): void {
    if (this.loading || this.invalidPeriod) {
      return;
    }

    this.loading = true;
    this.openRequest = null;
    this.photos = null;
    this.requests = null;
    this.filtersApplied = Boolean(this.filter.category || this.filter.initialDate || this.filter.finalDate);
    this.repairRequests.filter(this.filter).pipe(
      // takeUntilDestroyed cancela a assinatura ao sair da tela e finalize encerra o indicador de carregamento.
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.loading = false)
    ).subscribe({
      next: requests => this.requests = requests,
      error: (error: unknown) => this.errorHandler.handle(error)
    });
  }

  // Limpa os três filtros e refaz a consulta para mostrar todos os pedidos.
  clear(): void {
    this.filter = { category: '', initialDate: '', finalDate: '' };
    this.search();
  }

  // Troca o código recebido da API pelo rótulo apresentado na tabela.
  categoryLabel(value: RepairCategory): string {
    return this.categories.find(category => category.value === value)?.label ?? value;
  }

  // Carrega as fotos sob demanda para manter leve a consulta inicial.
  togglePhotos(request: RepairRequest): void {
    // A abertura de fotos é independente da busca da lista. Um novo clique no mesmo pedido fecha sua área.
    if (this.loadingPhotos) {
      return;
    }
    this.photos = null;
    if (this.openRequest === request) {
      this.openRequest = null;
      return;
    }

    this.openRequest = request;
    this.loadingPhotos = true;
    // Aplica o retorno apenas se o mesmo pedido ainda estiver aberto.
    this.repairRequests.photos(request.id).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.loadingPhotos = false)
    ).subscribe({
      next: photos => {
        if (this.openRequest === request) {
          this.photos = photos;
        }
      },
      error: (error: unknown) => {
        if (this.openRequest === request) {
          this.openRequest = null;
          this.errorHandler.handle(error);
        }
      }
    });
  }
}
