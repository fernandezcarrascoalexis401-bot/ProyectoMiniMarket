// Mapeado exacto de ProductoResponseDTO del backend (ms-producto)
export interface ProductoDTO {
  id:            number;
  nombre:        string;
  codigoBarras:  string;
  precioCompra:  number;
  precioVenta:   number;
  urlImagen:     string;
  activo:        boolean;
  categoria?:    { id: number; nombre: string } | null;
}

// Mapeado exacto de StockResponseDTO del backend
export interface StockDTO {
  id:                 number;
  producto:           ProductoDTO;
  cantidad:           number;
  fechaActualizacion: string;
}