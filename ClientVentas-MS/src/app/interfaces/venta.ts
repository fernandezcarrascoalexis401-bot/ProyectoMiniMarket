import { ClienteDTO } from './cliente';

// ── Requests ──────────────────────────────────────────────────────────────────

// venta.ts
export interface DetalleVentaRequestDTO {
  idProducto:     number;
  cantidad:       number;
  precioUnitario: number;
}

export interface VentaRequestDTO {
  idCliente:         number | null;
  clienteNuevo:      ClienteDTO | null;  // ← ESTE ES CRUCIAL
  idUsuarioVendedor: number;
  metodoPago:        string;
  codigoValidacion:  string | null;
  total:             number;
  detalles:          DetalleVentaRequestDTO[];
}

// ── Responses ─────────────────────────────────────────────────────────────────

export interface DetalleVentaResponseDTO {
  id:              number;
  idVenta:         number;
  idProducto:      number;
  nombreProducto:  string;
  cantidad:        number;
  precioUnitario:  number;
  subtotal:        number;
  ganancia:        number;
}

export interface VentaResponseDTO {
  id:                number;
  idCliente:         number;
  nombreCliente:     string;
  idUsuarioVendedor: number;
  fechaVenta:        string;
  metodoPago:        string;
  codigoValidacion:  string;
  total:             number;
  detalles:          DetalleVentaResponseDTO[];
}

export interface ResumenDiaDTO {
  totalIngresos:  number;   
  cantidadVentas: number;
  fecha:          string;
}




export type MetodoPago = 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA' | 'YAPE';


export interface ItemCarrito {
  idProducto:     number;
  nombreProducto: string;
  cantidad:       number;
  precioUnitario: number;
  subtotal:       number;
  stockDisponible: number;
}

export interface ResumenVentaDTO {
  idCliente:      number;
  totalVentas:    number;
  totalIngresos:  number;
}

export interface ProductoMasVendidoDTO {
  idProducto:     number;
  nombreProducto: string;  
  totalVendido:   number;
  ingresos:       number;
}