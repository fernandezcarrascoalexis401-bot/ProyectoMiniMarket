// src/app/core/services/venta.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { VentaRequest, VentaResponse, ScanResult } from '../models/venta.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class VentaService {
  private url = environment.apiVenta;

  constructor(private http: HttpClient) {}

  crear(venta: VentaRequest): Observable<VentaResponse> {
    return this.http.post<VentaResponse>(`${this.url}/ventas`, venta);
  }

  listarTodas(): Observable<VentaResponse[]> {
    return this.http.get<VentaResponse[]>(`${this.url}/ventas`);
  }

  obtenerPorId(id: number): Observable<VentaResponse> {
    return this.http.get<VentaResponse>(`${this.url}/ventas/${id}`);
  }

  // Escaneo Arduino — consulta producto por código de barras
  scanArduino(codigoBarras: string): Observable<ScanResult> {
    return this.http.get<ScanResult>(`${this.url}/arduino/scan/${codigoBarras}`);
  }

  resumenHoy(): Observable<any> {
    return this.http.get<any>(`${this.url}/ventas/reporte/hoy`);
  }
}