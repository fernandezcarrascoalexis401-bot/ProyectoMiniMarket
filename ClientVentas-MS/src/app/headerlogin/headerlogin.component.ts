import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MenuItem, RolNombre } from '../interfaces/auth';
import { AuthService } from '../services/auth.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-headerlogin',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './headerlogin.component.html',
  styleUrl: './headerlogin.component.css',
})
export class HeaderloginComponent {
  readonly authService = inject(AuthService);

  // ── Definición de menú por rol ────────────────────────────────────────────
  private readonly allMenuItems: MenuItem[] = [
    {
      label: 'Dashboard',
      icon: 'bi-speedometer2',
      route: '/home',
      roles: ['ADMIN', 'SUPERVISOR', 'VENTAS'],
    },
    {
      label: 'Productos',
      icon: 'bi-box-seam',
      route: '/productos',
      roles: ['ADMIN', 'VENTAS'],
    },
    {
      label: 'Categorías',
      icon: 'bi-tags',
      route: '/categorias',
      roles: ['ADMIN'],
    },
    {
      label: 'Stock',
      icon: 'bi-archive',
      route: '/stock',
      roles: ['ADMIN', 'SUPERVISOR'],
    },
    {
      label: 'Reportar Dañado',
      icon: 'bi-exclamation-octagon',
      route: '/reportar-danio',
      roles: ['ADMIN', 'SUPERVISOR'],
    },
  ];

  get menuItems(): MenuItem[] {
    const rol = this.authService.rolNombre() as RolNombre | null;
    if (!rol) return [];
    return this.allMenuItems.filter((item) => item.roles.includes(rol));
  }

  // ── Logout ────────────────────────────────────────────────────────────────

  onLogout(): void {
    Swal.fire({
      title: '¿Cerrar sesión?',
      text: 'Se cerrará tu sesión actual.',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, salir',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#0d6efd',
      cancelButtonColor: '#6c757d',
    }).then((result) => {
      if (result.isConfirmed) this.authService.logout();
    });
  }
}
