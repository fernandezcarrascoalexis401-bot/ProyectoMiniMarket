import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-venta-layout',
  standalone: true,
  imports: [RouterOutlet, CommonModule],
  templateUrl: './venta-layout.component.html',
  styleUrl: './venta-layout.component.css'
})
export class VentaLayoutComponent {

  readonly authService = inject(AuthService);

  onLogout(): void {
    Swal.fire({
      title: '¿Cerrar sesión?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, salir',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#0d6efd',
      cancelButtonColor: '#6c757d',
    }).then(result => {
      if (result.isConfirmed) this.authService.logout();
    });
  }
}
