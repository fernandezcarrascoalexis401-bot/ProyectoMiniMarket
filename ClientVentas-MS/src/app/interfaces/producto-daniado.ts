import { ProductoResponse } from './producto';

export interface ProductoDaniadoRequest {
  idProducto: number;
  idUsuarioAdmin: number;
  cantidad: number;
  justificacion: string;
}

export interface UsuarioAdminInfo {
  id: number;
  username: string;
  nombres: string;
  apellidos: string;
}

export interface ProductoDaniadoResponse {
  id: number;
  producto: ProductoResponse;
  usuarioAdmin: UsuarioAdminInfo;
  cantidad: number;
  justificacion: string;
  fechaReporte: string;
}

export interface ProductoDaniadoResumen {
  idProducto: number;
  nombreProducto: string;
  totalReportes: number;
  totalUnidadesDaniadas: number;
  ultimoReporte: string;
}