// Verifica a inicialização do componente raiz e a renderização da estrutura da aplicação.
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';

import { routes } from './app.routes';
import { AppComponent } from './app.component';
import { User } from './core/model';
import { REGISTER_REPAIR_REQUEST, SEARCH_REPAIR_REQUEST } from './repair-requests/repair-request.model';
import { AuthService } from './security/auth.service';
import { UserService } from './users/user.service';

// O bloco agrupa as verificações da estrutura raiz.
describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [
        provideHttpClient(),
        provideRouter(routes)
      ]
    }).compileComponents();
  });

  // Confirma que o Angular instancia o componente com as dependências de teste.
  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  // Confere o título definido no componente.
  it(`should have the 'Repare Aí' title`, () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app.title).toEqual('Repare Aí');
  });

  // Navega à rota de login e verifica se a estrutura compartilhada aparece na tela.
  it('should render the login route and footer', async () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    await TestBed.inject(Router).navigateByUrl('/');
    await fixture.whenStable();
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-login-form h1')?.textContent).toContain('Repare Aí');
    expect(compiled.querySelector('app-login-form h2')?.textContent).toContain('Entrar na sua conta');
    expect(compiled.querySelector('app-footer footer')).not.toBeNull();
  });

  for (const profile of ['MORADOR', 'PRESTADOR'] as const) {
    // O cenário compara os atalhos visíveis para contas com permissões diferentes.
    it(`should show the home links allowed for ${profile}`, async () => {
      const auth = TestBed.inject(AuthService);
      const permissions = profile === 'MORADOR' ? [REGISTER_REPAIR_REQUEST, SEARCH_REPAIR_REQUEST] : [];
      spyOnProperty(auth, 'isAuthenticated').and.returnValue(true);
      spyOnProperty(auth, 'jwtPayload').and.returnValue({
        sub: 'ana@example.com',
        name: 'Ana Silva',
        user_id: 7,
        authorities: ['ROLE_USER', ...permissions],
        exp: Math.floor(Date.now() / 1000) + 3600
      });
      const user = Object.assign(new User(), { name: 'Ana Silva', email: 'ana@example.com', profile });
      const findUser = spyOn(TestBed.inject(UserService), 'findById').and.resolveTo(user);

      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();
      await TestBed.inject(Router).navigateByUrl('/home');
      fixture.detectChanges();
      await fixture.whenStable();
      fixture.detectChanges();

      const compiled = fixture.nativeElement as HTMLElement;
      expect(findUser).toHaveBeenCalledOnceWith(7);
      expect(compiled.querySelector('app-home h1')?.textContent).toContain('Olá, Ana Silva!');
      expect(compiled.querySelector('app-home dl')?.textContent).toContain('ana@example.com');
      for (const path of ['/repair-requests/new', '/repair-requests']) {
        expect(compiled.querySelectorAll(`a[href="${path}"]`).length).toBe(profile === 'MORADOR' ? 2 : 0);
      }
    });
  }
});
