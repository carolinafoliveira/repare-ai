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
  readonly categories = REPAIR_CATEGORIES;
  readonly request: RepairRequestInput = { itemName: '', category: '', description: '' };
  saving = false;

  selectedFiles: File[] = [];
  fileNames = '';

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFiles = input.files ? Array.from(input.files) : [];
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

  get returnTo(): string {
    return this.auth.hasPermission(SEARCH_REPAIR_REQUEST) ? '/repair-requests' : '/home';
  }

  save(form: NgForm): void {
    if (this.saving || form.invalid) {
      return;
    }

    const itemName = this.request.itemName.trim();
    const description = this.request.description.trim();

    this.saving = true;
    this.messageService.clear();
    this.repairRequests.add({ itemName, category: this.request.category, description }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving = false)
    ).subscribe({
      next: () => {
        void this.router.navigate([this.returnTo]).then(() => {
          this.messageService.success('Solicitação de conserto cadastrada com sucesso!');
        });
      },
      error: (error: unknown) => this.errorHandler.handle(error)
    });
  }
}
