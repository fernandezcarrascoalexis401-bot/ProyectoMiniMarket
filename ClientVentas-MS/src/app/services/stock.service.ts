import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StockRequest, StockResponse } from '../interfaces/stock';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class StockService {

  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/producto/api/stock`;

  listar(): Observable<StockResponse[]> {
    return this.http.get<StockResponse[]>(`${this.base}/lista`);
  }

  buscarPorId(id: number): Observable<StockResponse> {
    return this.http.get<StockResponse>(`${this.base}/id/${id}`);
  }

  buscarPorProducto(idProducto: number): Observable<StockResponse> {
    return this.http.get<StockResponse>(`${this.base}/producto/${idProducto}`);
  }

  crear(request: StockRequest): Observable<StockResponse> {
    return this.http.post<StockResponse>(this.base, request);
  }

  actualizar(id: number, request: StockRequest): Observable<StockResponse> {
    return this.http.put<StockResponse>(`${this.base}/edit/${id}`, request);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  stockBajo(umbral: number = 5): Observable<StockResponse[]> {
    const params = new HttpParams().set('umbral', String(umbral));
    return this.http.get<StockResponse[]>(`${this.base}/alertas/bajo`, { params });
  }
}