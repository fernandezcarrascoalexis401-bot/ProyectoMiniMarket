// src/app/core/services/producto.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Producto } from '../models/producto.model';

@Injectable({
  providedIn: 'root'
})
export class ProductoService {

  // Debe apuntar al backend base: http://localhost:8080/api
  private url = environment.apiProducto;

  constructor(private http: HttpClient) {}

  // GET /api/productos/activos
  listarActivos(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/productos/activos`);
  }

  // GET /api/productos/barras/{codigoBarras}
  buscarPorCodigoBarras(codigo: string): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/productos/barras/${codigo}`);
  }

  // GET /api/productos/buscar?nombre=xxx
  buscarPorNombre(nombre: string): Observable<Producto[]> {
    return this.http.get<Producto[]>(
      `${this.url}/productos/buscar?nombre=${nombre}`
    );
  }

  // GET /api/productos/lista
  listarTodos(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/productos/lista`);
  }

  // GET /api/productos/id/{id}
  buscarPorId(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/productos/id/${id}`);
  }

  // POST /api/productos
  crear(producto: Producto): Observable<Producto> {
    return this.http.post<Producto>(`${this.url}/productos`, producto);
  }

  // PUT /api/productos/edit/{id}
  actualizar(id: number, producto: Producto): Observable<Producto> {
    return this.http.put<Producto>(
      `${this.url}/productos/edit/${id}`,
      producto
    );
  }

  // DELETE /api/productos/{id}
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/productos/${id}`);
  }

  // PATCH /api/productos/{id}/estado?activo=true|false
  cambiarEstado(id: number, activo: boolean): Observable<Producto> {
    return this.http.patch<Producto>(
      `${this.url}/productos/${id}/estado?activo=${activo}`,
      {}
    );
  }
}