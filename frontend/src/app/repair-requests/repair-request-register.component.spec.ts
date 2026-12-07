// Verifica o comportamento do formulário com as dependências simuladas.
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { API_BASE_URL } from '../core/api';
import { MessageService } from '../core/message.service';
import { AuthService } from '../security/auth.service';
import { SEARCH_REPAIR_REQUEST } from './repair-request.model';
import { RepairRequestRegisterComponent } from './repair-request-register.component';

// O ambiente de teste usa dublês para o serviço HTTP, a autenticação e a navegação.
describe('RepairRequestRegisterComponent', () => {
  const url = `${API_BASE_URL}/repair-requests`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RepairRequestRegisterComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  // A primeira parte do cenário exercita a validação dos controles antes do envio.
  it('validates the fields and returns to the list after saving', async () => {
    const fixture = TestBed.createComponent(RepairRequestRegisterComponent);
    spyOn(TestBed.inject(AuthService), 'hasPermission').withArgs(SEARCH_REPAIR_REQUEST).and.returnValue(true);
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    const http = TestBed.inject(HttpTestingController);
    const page = fixture.nativeElement as HTMLElement;

    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const submit = page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const item = page.querySelector<HTMLInputElement>('#itemName')!;
    const category = page.querySelector<HTMLSelectElement>('#category')!;
    const description = page.querySelector<HTMLTextAreaElement>('#description')!;

    // Uma sequência somente de espaços precisa manter o campo inválido.
    item.value = '   ';
    item.dispatchEvent(new Event('input'));
    item.dispatchEvent(new Event('blur'));
    fixture.detectChanges();
    expect(submit.disabled).toBeTrue();
    expect(item.getAttribute('aria-invalid')).toBe('true');
    http.expectNone(url);

    // Preenche os campos com valores válidos e espaços extras para verificar o conteúdo enviado.
    item.value = '  Cadeira  ';
    item.dispatchEvent(new Event('input'));
    category.value = 'MOVEIS';
    category.dispatchEvent(new Event('change'));
    description.value = '  Pé solto  ';
    description.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(submit.disabled).toBeFalse();

    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    fixture.detectChanges();
    expect(submit.textContent).toContain('Salvando');
    const request = http.expectOne(url);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ itemName: 'Cadeira', category: 'MOVEIS', description: 'Pé solto' });
    request.flush({ id: 1 }, { status: 201, statusText: 'Created' });

    await fixture.whenStable();
    expect(navigate).toHaveBeenCalledOnceWith(['/repair-requests']);
    expect(TestBed.inject(MessageService).messages).toContain('Solicitação de conserto cadastrada com sucesso!');
  });

  // Confere o destino de retorno quando a conta não tem permissão para ver a lista.
  it('links back to the home page when the user lacks list permission', () => {
    const fixture = TestBed.createComponent(RepairRequestRegisterComponent);
    spyOn(TestBed.inject(AuthService), 'hasPermission').and.returnValue(false);
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('.register-back')?.getAttribute('href')).toBe('/home');
  });
});
