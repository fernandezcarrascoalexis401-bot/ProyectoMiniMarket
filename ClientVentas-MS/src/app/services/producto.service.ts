import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductoRequest, ProductoResponse } from '../interfaces/producto';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductoService {

  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/producto/api/productos`;

  listar(): Observable<ProductoResponse[]> {
    return this.http.get<ProductoResponse[]>(`${this.base}/lista`);
  }

  listarActivos(): Observable<ProductoResponse[]> {
    return this.http.get<ProductoResponse[]>(`${this.base}/activos`);
  }

  buscarPorId(id: number): Observable<ProductoResponse> {
    return this.http.get<ProductoResponse>(`${this.base}/id/${id}`);
  }

  buscarPorNombre(nombre: string): Observable<ProductoResponse[]> {
    const params = new HttpParams().set('nombre', nombre);
    return this.http.get<ProductoResponse[]>(`${this.base}/buscar`, { params });
  }

  buscarPorCodigoBarras(codigo: string): Observable<ProductoResponse> {
    return this.http.get<ProductoResponse>(`${this.base}/barras/${codigo}`);
  }

  crear(request: ProductoRequest): Observable<ProductoResponse> {
    return this.http.post<ProductoResponse>(this.base, request);
  }

  actualizar(id: number, request: ProductoRequest): Observable<ProductoResponse> {
    return this.http.put<ProductoResponse>(`${this.base}/edit/${id}`, request);
  }

  cambiarEstado(id: number, activo: boolean): Observable<ProductoResponse> {
    const params = new HttpParams().set('activo', String(activo));
    return this.http.patch<ProductoResponse>(`${this.base}/${id}/estado`, null, { params });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}