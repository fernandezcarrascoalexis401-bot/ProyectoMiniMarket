import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  VentaRequestDTO,
  VentaResponseDTO,
  ResumenDiaDTO,
  ResumenVentaDTO
} from '../interfaces/venta';

import { ClienteDTO } from '../interfaces/cliente';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class VentaService {

  private readonly http = inject(HttpClient);

  // Gateway -> ms-venta
  private readonly BASE = `${environment.apiUrl}/venta/api/ventas`;

  // ==========================
  // CRUD
  // ==========================

  crear(request: VentaRequestDTO): Observable<VentaResponseDTO> {
    return this.http.post<VentaResponseDTO>(this.BASE, request);
  }

  obtenerPorId(id: number): Observable<VentaResponseDTO> {
    return this.http.get<VentaResponseDTO>(`${this.BASE}/${id}`);
  }

  obtenerTodas(): Observable<VentaResponseDTO[]> {
    return this.http.get<VentaResponseDTO[]>(this.BASE);
  }

  actualizar(
    id: number,
    request: VentaRequestDTO
  ): Observable<VentaResponseDTO> {
    return this.http.put<VentaResponseDTO>(
      `${this.BASE}/${id}`,
      request
    );
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/${id}`);
  }

  // ==========================
  // Consultas
  // ==========================

  obtenerPorCliente(idCliente: number): Observable<VentaResponseDTO[]> {
    return this.http.get<VentaResponseDTO[]>(
      `${this.BASE}/cliente/${idCliente}`
    );
  }

  obtenerPorVendedor(idVendedor: number): Observable<VentaResponseDTO[]> {
    return this.http.get<VentaResponseDTO[]>(
      `${this.BASE}/vendedor/${idVendedor}`
    );
  }

  obtenerPorFecha(
    inicio: string,
    fin: string
  ): Observable<VentaResponseDTO[]> {
    return this.http.get<VentaResponseDTO[]>(
      `${this.BASE}/fecha`,
      {
        params: {
          inicio,
          fin
        }
      }
    );
  }

  // ==========================
  // Reportes
  // ==========================

  resumenHoy(): Observable<ResumenDiaDTO> {
    return this.http.get<ResumenDiaDTO>(
      `${this.BASE}/reporte/hoy`
    );
  }

  clienteQueComproMas(): Observable<ResumenVentaDTO[]> {
    return this.http.get<ResumenVentaDTO[]>(
      `${this.BASE}/reporte/cliente-mas-compras`
    );
  }

  ingresosPorFecha(
    inicio: string,
    fin: string
  ): Observable<number> {
    return this.http.get<number>(
      `${this.BASE}/reporte/ingresos-por-fecha`,
      {
        params: {
          inicio,
          fin
        }
      }
    );
  }

  ingresosPorVendedor(
    idVendedor: number
  ): Observable<number> {
    return this.http.get<number>(
      `${this.BASE}/reporte/ingresos-vendedor/${idVendedor}`
    );
  }

  ventasPorMetodoPago(): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.BASE}/reporte/ventas-por-metodo-pago`
    );
  }

  // ==========================
  // Cliente
  // ==========================

  buscarClientePorDni(dni: string): Observable<ClienteDTO> {
    return this.http.get<ClienteDTO>(
      `${this.BASE}/cliente/dni/${dni}`
    );
  }

  // ==========================
  // Producto más vendido
  // (DetalleVentaController)
  // ==========================

  productoMasVendido(): Observable<any[]> {
    return this.http.get<any[]>(
      `${environment.apiUrl}/venta/api/detalles-venta/reporte/producto-mas-vendido`
    );
  }

}