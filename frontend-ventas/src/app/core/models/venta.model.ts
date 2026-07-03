import { Cliente } from './cliente.model';

export interface DetalleVentaRequest {
  idProducto:     number;
  cantidad:       number;
  precioUnitario: number;
}

export interface DetalleVentaResponse {
  id:             number;
  idVenta:        number;
  idProducto:     number;
  nombreProducto: string;
  cantidad:       number;
  precioUnitario: number;
  subtotal:       number;
  ganancia:       number;
}

export interface VentaRequest {
  idCliente:          number | null;
  clienteNuevo:       Cliente | null;
  idUsuarioVendedor:  number;
  metodoPago:         string;
  codigoValidacion:   string;
  total:              number;
  detalles:           DetalleVentaRequest[];
}

export interface VentaResponse {
  id:                 number;
  idCliente:          number;
  nombreCliente:      string;
  idUsuarioVendedor:  number;
  fechaVenta:         string;
  metodoPago:         string;
  codigoValidacion:   string;
  total:              number;
  detalles:           DetalleVentaResponse[];
}

export interface ScanResult {
  codigoBarras:    string;
  producto:        any;
  stockDisponible: number;
  mensaje:         string;
}