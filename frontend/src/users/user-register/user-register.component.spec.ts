import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { API_BASE_URL } from '../../app/core/api';
import { MessageService } from '../../app/core/message.service';
import { UserRegisterComponent } from './user-register.component';

describe('UserRegisterComponent', () => {
  const url = `${API_BASE_URL}/users`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [UserRegisterComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  for (const profile of ['MORADOR', 'PRESTADOR']) {
    it(`validates and submits the ${profile} registration`, async () => {
      const fixture = TestBed.createComponent(UserRegisterComponent);
      const page = fixture.nativeElement as HTMLElement;
      const http = TestBed.inject(HttpTestingController);
      const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);

      fixture.detectChanges();
      await fixture.whenStable();
      fixture.detectChanges();

      const form = page.querySelector('form')!;
      const submit = form.querySelector<HTMLButtonElement>('button[type="submit"]')!;
      const setField = (id: string, value: string) => {
        const field = form.querySelector<HTMLInputElement | HTMLSelectElement>(`#${id}`)!;
        field.value = value;
        field.dispatchEvent(new Event(field.tagName === 'SELECT' ? 'change' : 'input'));
      };
      const submitForm = () => {
        form.dispatchEvent(new Event('submit', { cancelable: true }));
        fixture.detectChanges();
      };

      expect(form.querySelector('a')?.getAttribute('href')).toBe('/login');
      submitForm();
      expect(form.textContent).toContain('Informe o nome');
      http.expectNone(url);

      setField('name', 'Cadastro de teste');
      setField('email', 'email-invalido');
      setField('password', 'abc');
      setField('passwordConfirmation', 'abc');
      setField('birthDate', '1990-04-23');
      setField('gender', 'PREFIRO_NAO_DIZER');
      setField('neighborhood', 'Centro');
      setField('profile', profile);
      submitForm();
      expect(form.textContent).toContain('Informe um e-mail válido');
      expect(form.textContent).toContain('Mínimo de 8 caracteres');
      http.expectNone(url);

      setField('email', 'cadastro@example.test');
      setField('password', 'Teste1234');
      setField('passwordConfirmation', 'OutraSenha');
      submitForm();
      expect(form.querySelector('#confirmation-mismatch')?.textContent).toContain('As senhas não conferem');
      http.expectNone(url);

      for (const id of ['password', 'passwordConfirmation']) {
        const toggle = form.querySelector<HTMLButtonElement>(`[aria-controls="${id}"]`)!;
        const input = form.querySelector<HTMLInputElement>(`#${id}`)!;
        expect(toggle.type).toBe('button');
        toggle.click();
        fixture.detectChanges();
        expect(input.type).toBe('text');
        toggle.click();
        fixture.detectChanges();
        expect(input.type).toBe('password');
      }
      http.expectNone(url);

      const displayName = form.querySelector('#displayName');
      if (profile === 'PRESTADOR') {
        expect(displayName).not.toBeNull();
        await fixture.whenStable();
        setField('displayName', 'Oficina de teste');
      } else {
        expect(displayName).toBeNull();
      }
      setField('passwordConfirmation', 'Teste1234');
      submitForm();
      expect(submit.disabled).toBeTrue();
      expect(submit.textContent).toContain('Salvando');
      const request = http.expectOne({ method: 'POST', url });
      expect(request.request.body).toEqual({
        name: 'Cadastro de teste',
        email: 'cadastro@example.test',
        password: 'Teste1234',
        birthDate: '23/04/1990',
        gender: 'PREFIRO_NAO_DIZER',
        neighborhood: 'Centro',
        profile,
        displayName: profile === 'PRESTADOR' ? 'Oficina de teste' : ''
      });
      request.flush({ id: 1 }, { status: 201, statusText: 'Created' });
      await fixture.whenStable();
      fixture.detectChanges();

      expect(submit.disabled).toBeFalse();
      expect(navigate).toHaveBeenCalledOnceWith(['/login']);
      expect(TestBed.inject(MessageService).messages).toContain('Usuário cadastrado com sucesso! Faça o login.');
    });
  }
});
