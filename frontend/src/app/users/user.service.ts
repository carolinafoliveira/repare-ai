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

  add(user: User): Promise<User> {
    const body = User.toJson(user);
    return firstValueFrom(this.http.post<User>(this.usersUrl, body));
  }

  findById(id: number): Promise<User> {
    return firstValueFrom(this.http.get<User>(`${this.usersUrl}/${id}`));
  }
}
