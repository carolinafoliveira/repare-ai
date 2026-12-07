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
  readonly categories = REPAIR_CATEGORIES;
  readonly registerPermission = REGISTER_REPAIR_REQUEST;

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

  ngOnInit(): void {
    this.search();
  }

  get invalidPeriod(): boolean {
    const { initialDate, finalDate } = this.filter;
    return Boolean(initialDate && finalDate && initialDate > finalDate);
  }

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
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.loading = false)
    ).subscribe({
      next: requests => this.requests = requests,
      error: (error: unknown) => this.errorHandler.handle(error)
    });
  }

  clear(): void {
    this.filter = { category: '', initialDate: '', finalDate: '' };
    this.search();
  }

  categoryLabel(value: RepairCategory): string {
    return this.categories.find(category => category.value === value)?.label ?? value;
  }

  // Carrega as fotos sob demanda para manter leve a consulta inicial.
  togglePhotos(request: RepairRequest): void {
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
