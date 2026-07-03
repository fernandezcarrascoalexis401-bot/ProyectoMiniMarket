// services/cliente.service.ts
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ClienteDTO } from '../interfaces/cliente';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);

  private readonly BASE_VENTA   = `${environment.apiUrl}/venta/api/ventas`;
  private readonly BASE_CLIENTE = `${environment.apiUrl}/cliente/api/clientes`;

  buscarPorDni(dni: string): Observable<ClienteDTO> {
    return this.http.get<ClienteDTO>(`${this.BASE_VENTA}/cliente/dni/${dni}`);
  }

  crear(cliente: ClienteDTO): Observable<ClienteDTO> {
    return this.http.post<ClienteDTO>(this.BASE_CLIENTE, cliente);
  }
listarTodos(): Observable<ClienteDTO[]> {
  return this.http.get<ClienteDTO[]>(`${this.BASE_CLIENTE}/lista`);
}
}