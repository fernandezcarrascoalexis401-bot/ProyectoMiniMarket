export interface Categoria {
  id:     number;
  nombre: string;
}

export interface Producto {
  id:           number;
  categoria:    Categoria;
  codigoBarras: string;
  nombre:       string;
  precioCompra: number;
  precioVenta:  number;
  urlImagen:    string;
  activo:       boolean;
}