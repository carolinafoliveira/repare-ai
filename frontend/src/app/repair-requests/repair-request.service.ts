// Concentra as chamadas HTTP de cadastro, listagem e consulta das fotos.
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../core/api';
import { RepairRequest, RepairRequestFilter, RepairRequestInput } from './repair-request.model';

@Injectable({ providedIn: 'root' })
export class RepairRequestService {
  // Monta a URL específica do recurso de solicitações.
  private readonly url = `${API_BASE_URL}/repair-requests`;

  constructor(private readonly http: HttpClient) {}

  // Omite filtros vazios para que a API os trate como opcionais.
  filter(filter: RepairRequestFilter): Observable<RepairRequest[]> {
    const params = Object.fromEntries(Object.entries(filter).filter(([, value]) => value !== ''));
    return this.http.get<RepairRequest[]>(this.url, { params });
  }

  add(input: RepairRequestInput, photos: readonly File[] = []): Observable<RepairRequest> {
    // Preserva o envio em JSON para solicitações sem arquivos.
    if (!photos.length) {
      return this.http.post<RepairRequest>(this.url, input);
    }

    // Envia os dados em JSON e cada foto como parte do mesmo formulário.
    // Cria o corpo multipart com uma parte JSON e uma parte por foto.
    const form = new FormData();
    form.append('request', new Blob([JSON.stringify(input)], { type: 'application/json' }));
    for (const photo of photos) {
      form.append('photos', photo);
    }
    return this.http.post<RepairRequest>(this.url, form);
  }

  // Usa o HttpClient para enviar o token de acesso também na consulta das fotos.
  photos(requestId: number): Observable<string[]> {
    return this.http.get<string[]>(`${this.url}/${requestId}/photos`);
  }
}
