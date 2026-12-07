// Verifica o comportamento da lista com um serviço de solicitações simulado.
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { API_BASE_URL } from '../core/api';
import { RepairRequestListComponent } from './repair-request-list.component';

// As dependências simuladas deixam o teste controlar os dados e falhas da API.
describe('RepairRequestListComponent', () => {
  const url = `${API_BASE_URL}/repair-requests`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RepairRequestListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  // Verifica se a tela muda entre carregamento, resultado e ausência de pedidos conforme o filtro.
  it('shows loading, results and empty messages according to the submitted filters', () => {
    const fixture = TestBed.createComponent(RepairRequestListComponent);
    const component = fixture.componentInstance;
    const page = fixture.nativeElement as HTMLElement;
    const http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();
    expect(page.textContent).toContain('Carregando solicitações');
    expect(page.querySelector('.empty-results')).toBeNull();
    http.expectOne(url).flush([]);
    fixture.detectChanges();
    expect(page.textContent).toContain('Você ainda não possui solicitações');

    // Aplica a categoria escolhida no componente para conferir o caminho de busca filtrada.
    component.filter.category = 'MOVEIS';
    fixture.detectChanges();
    expect(page.textContent).toContain('Você ainda não possui solicitações');
    component.search();
    http.expectOne(`${url}?category=MOVEIS`).flush([]);
    fixture.detectChanges();
    expect(page.textContent).toContain('não há solicitações para os filtros informados');

    component.clear();
    http.expectOne(url).flush([
      { id: 1, itemName: 'Mesa', category: 'MOVEIS', description: 'Pé solto', createdDate: '05/12/2026' }
    ]);
    fixture.detectChanges();
    expect(page.querySelector('tbody')?.textContent).toContain('Mesa');
    expect(page.querySelector('.empty-results')).toBeNull();
  });

  // Exercita o erro do serviço e verifica que ele tem seu próprio estado.
  it('distinguishes request failure from an empty result', () => {
    const fixture = TestBed.createComponent(RepairRequestListComponent);
    spyOn(console, 'error');
    fixture.detectChanges();
    TestBed.inject(HttpTestingController).expectOne(url).flush(null, {
      status: 500,
      statusText: 'Internal Server Error'
    });
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.textContent).toContain('Não foi possível carregar as solicitações');
    expect(page.querySelector('.empty-results')).toBeNull();
  });
});
