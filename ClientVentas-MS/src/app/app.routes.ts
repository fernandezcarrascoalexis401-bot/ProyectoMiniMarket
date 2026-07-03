import { Routes } from '@angular/router';
import { MainLayautComponent }   from './layouts/main-layaut/main-layaut.component';
import { VentaLayoutComponent }  from './layouts/venta-layout/venta-layout.component';
import { LoginComponent }        from './pages/login/login.component';
import { RegisterComponent }     from './pages/register/register.component';
import { UnauthorizedComponent } from './pages/unauthorized/unauthorized.component';
import { authGuard }             from './guards/auth.guard';
import { roleGuard }             from './guards/role.guard';

export const routes: Routes = [

  { path: 'login',        component: LoginComponent },
  { path: 'register',     component: RegisterComponent },
  { path: 'unauthorized', component: UnauthorizedComponent },

  {
    path: '',
    component: MainLayautComponent,
    canActivate: [authGuard],
    children: [

      { path: '', redirectTo: 'productos', pathMatch: 'full' },

      {
        path: 'productos',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/productos/productos.component')
            .then(m => m.ProductosComponent),
      },

      {
        path: 'categorias',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/categorias/categorias.component')
            .then(m => m.CategoriasComponent),
      },

      {
        path: 'stock',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] },
        loadComponent: () =>
          import('./pages/stock/stock.component')
            .then(m => m.StockComponent),
      },

      {
        path: 'reportes',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] },
        loadComponent: () =>
          import('./pages/reportes/reportes.component')
            .then(m => m.ReportesComponent),
      },

      {
        path: 'gestion-usuarios',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/gestion-usuarios/gestion-usuarios.component')
            .then(m => m.GestionUsuariosComponent),
      },

      {
        path: 'usuarios',
        redirectTo: 'gestion-usuarios',
        pathMatch: 'full'
      },

      {
        path: 'reportar-danio',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] },
        loadComponent: () =>
          import('./pages/reportar-danio/reportar-danio.component')
            .then(m => m.ReportarDanioComponent),
      },

      {
        path: 'perdidas',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/perdidas/perdidas.component')
            .then(m => m.PerdidasComponent),
      },

      {
        path: 'finanzas',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/finanzas/finanzas.component')
            .then(m => m.FinanzasComponent),
      },

    ],
  },

  {
    path: 'punto-venta',
    component: VentaLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['VENTAS'] },
    children: [

      { path: '', redirectTo: 'registrar', pathMatch: 'full' },

      {
        path: 'registrar',
        loadComponent: () =>
          import('./pages/ventas/ventas.component')
            .then(m => m.VentasComponent),
      },

      {
        path: 'historial',
        loadComponent: () =>
          import('./pages/ventas/ventas-historial/ventas-historial.component')
            .then(m => m.VentasHistorialComponent),
      },
      {
        path: 'historial/:id',
        loadComponent: () =>
          import('./pages/ventas/venta-detalle/venta-detalle.component')
            .then(m => m.VentaDetalleComponent),
      },

    ],
  },

  { path: '**', redirectTo: '/login' },
];