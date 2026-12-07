// Gerencia o login, a leitura do JWT e a sessão local da aba do navegador.
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { API_BASE_URL } from '../core/api';

// Define o contrato retornado pelo endpoint de login.
export interface LoginResponse {
  accessToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  userId: number;
  name: string;
  profile: 'MORADOR' | 'PRESTADOR';
}

// Define os campos do JWT que o Angular consulta para identificar a sessão.
export interface JwtPayload {
  sub: string;
  name: string;
  user_id: number;
  authorities: string[];
  exp: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly tokenKey = 'repare-ai-access-token';
  private readonly loginUrl = `${API_BASE_URL}/auth/login`;
  private payload: JwtPayload | null = null;

  // Tenta recuperar uma sessão existente assim que o serviço é instanciado.
  constructor(private readonly http: HttpClient) {
    this.loadToken();
  }

  // Envia as credenciais e salva o token após receber o retorno da API.
  login(email: string, password: string): Promise<LoginResponse> {
    return firstValueFrom(this.http.post<LoginResponse>(this.loginUrl, { email, password }))
      .then(response => {
        this.storeToken(response.accessToken);
        return response;
      });
  }

  // Recupera o token da sessão da aba e descarta credenciais inválidas ou vencidas.
  get accessToken(): string | null {
    const token = sessionStorage.getItem(this.tokenKey);
    if (!token) {
      this.payload = null;
      return null;
    }

    const payload = this.decodeToken(token);
    if (!payload || payload.exp * 1000 <= Date.now()) {
      this.logout();
      return null;
    }

    this.payload = payload;
    return token;
  }

  // Examina o prazo armazenado para identificar uma sessão expirada antes do redirecionamento.
  get isStoredTokenExpired(): boolean {
    const token = sessionStorage.getItem(this.tokenKey);
    if (!token) {
      return false;
    }

    const payload = this.decodeToken(token);
    return !payload || payload.exp * 1000 <= Date.now();
  }

  // A leitura do payload revalida o token salvo antes de retornar a identidade.
  get jwtPayload(): JwtPayload | null {
    void this.accessToken;
    return this.payload;
  }

  get isAuthenticated(): boolean {
    return this.accessToken !== null;
  }

  // As verificações de permissão usam a lista de autorizações da sessão atual.
  hasPermission(permission: string): boolean {
    return this.jwtPayload?.authorities.includes(permission) ?? false;
  }

  hasAnyPermission(permissions: readonly string[]): boolean {
    return permissions.some(permission => this.hasPermission(permission));
  }

  // Remove a cópia persistida na aba e limpa os dados em memória.
  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
    this.payload = null;
  }

  private loadToken(): void {
    void this.accessToken;
  }

  // Salva o JWT na sessão da aba após validar se ele pode ser lido.
  private storeToken(token: string): void {
    const payload = this.decodeToken(token);
    if (!payload || payload.exp * 1000 <= Date.now()) {
      throw new Error('A API retornou um token JWT inválido ou expirado.');
    }

    sessionStorage.setItem(this.tokenKey, token);
    this.payload = payload;
  }

  // Lê os campos usados pelo Angular. A assinatura é validada pelo servidor.
  private decodeToken(token: string): JwtPayload | null {
    try {
      const payloadPart = token.split('.')[1];
      if (!payloadPart) {
        return null;
      }

      const base64 = payloadPart.replace(/-/g, '+').replace(/_/g, '/');
      const paddedBase64 = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');
      const decodedBytes = Uint8Array.from(atob(paddedBase64), character => character.charCodeAt(0));
      const value: unknown = JSON.parse(new TextDecoder().decode(decodedBytes));

      if (typeof value !== 'object' || value === null) {
        return null;
      }

      const claims = value as Record<string, unknown>;
      if (
        typeof claims['sub'] !== 'string'
        || typeof claims['name'] !== 'string'
        || typeof claims['user_id'] !== 'number'
        || typeof claims['exp'] !== 'number'
        || !Array.isArray(claims['authorities'])
        || !claims['authorities'].every(authority => typeof authority === 'string')
      ) {
        return null;
      }

      return {
        sub: claims['sub'],
        name: claims['name'],
        user_id: claims['user_id'],
        authorities: claims['authorities'],
        exp: claims['exp']
      };
    } catch {
      return null;
    }
  }
}
