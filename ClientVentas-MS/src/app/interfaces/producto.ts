import { CategoriaResponse } from './categoria';

export interface ProductoRequest {
  idCategoria: number;
  nombre: string;
  precioCompra: number;
  precioVenta: number;
  urlImagen: string;
  activo: boolean;
}

export interface ProductoResponse {
  id: number;
  categoria: CategoriaResponse;
  codigoBarras: string;
  nombre: string;
  precioCompra: number;
  precioVenta: number;
  urlImagen: string;
  activo: boolean;
}