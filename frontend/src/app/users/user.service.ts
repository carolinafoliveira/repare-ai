// Faz as chamadas de cadastro e consulta de contas ao backend.
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { API_BASE_URL } from '../core/api';
import { User } from '../core/model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private readonly usersUrl = `${API_BASE_URL}/users`;

  constructor(private readonly http: HttpClient) {}

  // Converte o modelo em JSON antes de enviar o cadastro e converte o retorno HTTP em Promise.
  add(user: User): Promise<User> {
    const body = User.toJson(user);
    return firstValueFrom(this.http.post<User>(this.usersUrl, body));
  }

  // Consulta o perfil pelo identificador usado no painel.
  findById(id: number): Promise<User> {
    return firstValueFrom(this.http.get<User>(`${this.usersUrl}/${id}`));
  }
}
