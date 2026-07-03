// src/app/core/services/cliente.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cliente } from '../models/cliente.model';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private url = environment.apiVenta; // usamos el endpoint del ms-venta

  constructor(private http: HttpClient) {}

  // Busca por DNI — este es el que usa el formulario de nueva venta
  buscarPorDni(dni: string): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.url}/ventas/cliente/dni/${dni}`);
  }
}