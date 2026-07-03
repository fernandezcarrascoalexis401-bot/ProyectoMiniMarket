import { Component, inject, computed } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterModule, CommonModule],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  // Señales reactivas del auth service
  readonly isLogged = this.authService.isLogged;
  readonly nombreCompleto = this.authService.nombreCompleto;
  readonly rolNombre = this.authService.rolNombre;

  // Items del menú dinámicos según el rol
  readonly visibleMenuItems = computed(() => {
    const rol = this.rolNombre();
    const items = [];

    if (rol === 'ADMIN') {
      items.push(
        { route: '/productos',        label: 'Productos',  icon: 'bi-box-seam'              },
        { route: '/categorias',       label: 'Categorías', icon: 'bi-tags'                  },
        { route: '/gestion-usuarios', label: 'Usuarios',   icon: 'bi-people'                },
        { route: '/stock',            label: 'Stock',      icon: 'bi-clipboard-data'        },
        { route: '/reportes',         label: 'Reportes',   icon: 'bi-bar-chart'             },
        { route: '/perdidas',         label: 'Pérdidas',   icon: 'bi-exclamation-triangle'  },
        { route: '/finanzas',         label: 'Finanzas',   icon: 'bi-currency-dollar'       }
      );
    } else if (rol === 'SUPERVISOR') {
      items.push(
        { route: '/stock',          label: 'Stock',          icon: 'bi-clipboard-data'     },
        { route: '/reportar-danio', label: 'Reportar Daño',  icon: 'bi-exclamation-triangle' },
        { route: '/reportes',       label: 'Reportes',       icon: 'bi-bar-chart'          }
      );
    } else if (rol === 'VENTAS') {
      items.push(
        { route: '/ventas', label: 'Punto de Venta', icon: 'bi-cart' }
      );
    }

    return items;
  });

  onLogout() {
    this.authService.logout();
  }
}