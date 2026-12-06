import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../core/api';
import { RepairRequest, RepairRequestFilter, RepairRequestInput } from './repair-request.model';

@Injectable({ providedIn: 'root' })
export class RepairRequestService {
  private readonly url = `${API_BASE_URL}/repair-requests`;

  constructor(private readonly http: HttpClient) {}

  filter(filter: RepairRequestFilter): Observable<RepairRequest[]> {
    const params = Object.fromEntries(Object.entries(filter).filter(([, value]) => value !== ''));
    return this.http.get<RepairRequest[]>(this.url, { params });
  }

  add(input: RepairRequestInput): Observable<RepairRequest> {
    return this.http.post<RepairRequest>(this.url, input);
  }
}
