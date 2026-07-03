import { ProductoResponse } from './producto';

export interface StockRequest {
  idProducto: number;
  cantidad: number;
}

export interface StockResponse {
  id: number;
  producto: ProductoResponse;
  cantidad: number;
  fechaActualizacion: string; // ISO string desde Java LocalDateTime
}