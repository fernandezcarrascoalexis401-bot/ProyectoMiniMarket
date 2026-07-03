import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ProductoDaniadoRequest,
  ProductoDaniadoResponse,
  ProductoDaniadoResumen
} from '../interfaces/producto-daniado';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductoDaniadoService {

  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/producto/api/producto-daniado`;

  listar(): Observable<ProductoDaniadoResponse[]> {
    return this.http.get<ProductoDaniadoResponse[]>(`${this.base}/lista`);
  }

  registrar(request: ProductoDaniadoRequest): Observable<ProductoDaniadoResponse> {
    return this.http.post<ProductoDaniadoResponse>(this.base, request);
  }

  buscarPorProducto(idProducto: number): Observable<ProductoDaniadoResponse[]> {
    return this.http.get<ProductoDaniadoResponse[]>(`${this.base}/producto/${idProducto}`);
  }

  buscarPorUsuario(idUsuarioAdmin: number): Observable<ProductoDaniadoResponse[]> {
    return this.http.get<ProductoDaniadoResponse[]>(`${this.base}/usuario/${idUsuarioAdmin}`);
  }

  resumenPorProducto(): Observable<ProductoDaniadoResumen[]> {
    return this.http.get<ProductoDaniadoResumen[]>(`${this.base}/resumen`);
  }

  buscarPorRangoFecha(inicio: string, fin: string): Observable<ProductoDaniadoResponse[]> {
    const params = new HttpParams().set('inicio', inicio).set('fin', fin);
    return this.http.get<ProductoDaniadoResponse[]>(`${this.base}/reporte/fecha`, { params });
  }
}