import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductoDTO, StockDTO } from '../interfaces/producto-ventas';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductoService {

  private readonly http = inject(HttpClient);

  private readonly BASE_PRODUCTO = `${environment.apiUrl}/producto/api/productos`;
  private readonly BASE_STOCK    = `${environment.apiUrl}/producto/api/stock`;

  buscarPorCodigoBarras(codigoBarras: string): Observable<ProductoDTO> {
    return this.http.get<ProductoDTO>(`${this.BASE_PRODUCTO}/barras/${codigoBarras}`);
  }

  buscarPorId(id: number): Observable<ProductoDTO> {
    return this.http.get<ProductoDTO>(`${this.BASE_PRODUCTO}/id/${id}`);
  }

  obtenerStock(idProducto: number): Observable<StockDTO> {
    return this.http.get<StockDTO>(`${this.BASE_STOCK}/producto/${idProducto}`);
  }

  /** NUEVO: lista todos los productos activos para el catálogo del POS */
  listarActivos(): Observable<ProductoDTO[]> {
    return this.http.get<ProductoDTO[]>(`${this.BASE_PRODUCTO}/activos`);
  }

  /** NUEVO: buscar por nombre (autocompletar mientras escribe) */
  buscarPorNombre(nombre: string): Observable<ProductoDTO[]> {
    return this.http.get<ProductoDTO[]>(`${this.BASE_PRODUCTO}/buscar`, {
      params: { nombre },
    });
  }

  listarTodoElStock(): Observable<StockDTO[]> {
    return this.http.get<StockDTO[]>(`${this.BASE_STOCK}/lista`);
  }
}