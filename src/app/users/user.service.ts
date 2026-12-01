import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { User } from '../core/model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private readonly usersUrl = 'http://localhost:8080/api/users';

  constructor(private readonly http: HttpClient) {}

  add(user: User): Promise<User> {
    const body = User.toJson(user);
    return firstValueFrom(this.http.post<User>(this.usersUrl, body));
  }
}
