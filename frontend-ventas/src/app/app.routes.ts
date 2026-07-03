import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'ventas/nueva',
    pathMatch: 'full'
  },
  {
    path: 'ventas/nueva',
    loadComponent: () =>
      import('./pages/ventas/nueva-venta/nueva-venta')
        .then(m => m.NuevaVenta)
  },
  {
    path: 'ventas/lista',
    loadComponent: () =>
      import('./pages/ventas/lista-ventas/lista-ventas')
        .then(m => m.ListaVentas)
  },
  {
    path: 'productos',
    loadComponent: () =>
      import('./pages/productos/lista-productos/lista-productos')
        .then(m => m.ListaProductos)
  },
];