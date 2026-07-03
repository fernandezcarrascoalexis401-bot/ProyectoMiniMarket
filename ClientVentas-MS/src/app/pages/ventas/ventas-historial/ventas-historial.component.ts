import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ClienteService } from '../../../services/cliente.service';
import { VentaResponseDTO } from '../../../interfaces/venta';
import { ClienteDTO } from '../../../interfaces/cliente';
import Swal from 'sweetalert2';
import { VentaService } from '../../../services/venta.service';

type ModoVista = 'todas' | 'por-cliente';

@Component({
  selector: 'app-ventas-historial',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './ventas-historial.component.html',
  styleUrls: ['./ventas-historial.component.css']
})
export class VentasHistorialComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly ventaService = inject(VentaService);
  private readonly clienteService = inject(ClienteService);

  readonly modo = signal<ModoVista>('todas');
  readonly cargando = signal(false);
  readonly ventas = signal<VentaResponseDTO[]>([]);
  readonly clienteActivo = signal<ClienteDTO | null>(null);

  // ── Totales calculados sobre la lista filtrada actual ────────────────────
  readonly totalGastado = computed(() =>
    this.ventas().reduce((acc, v) => acc + v.total, 0)
  );

  readonly cantidadVentas = computed(() => this.ventas().length);

  formBuscarCliente: FormGroup = this.fb.group({
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
  });

  ngOnInit(): void {
    this.cargarTodas();
  }

  // =========================================================================
  // CARGAR TODAS LAS VENTAS
  // =========================================================================
  cargarTodas(): void {
    this.modo.set('todas');
    this.clienteActivo.set(null);
    this.cargando.set(true);

    this.ventaService.obtenerTodas().subscribe({
      next: (data) => {
        this.ventas.set(
          [...data].sort((a, b) =>
            new Date(b.fechaVenta).getTime() - new Date(a.fechaVenta).getTime()
          )
        );
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire({ icon: 'error', title: 'Error al cargar las ventas' });
      },
    });
  }

  // =========================================================================
  // BUSCAR HISTORIAL DE UN CLIENTE ESPECÍFICO
  // =========================================================================
  buscarPorCliente(): void {
    if (this.formBuscarCliente.invalid) {
      this.formBuscarCliente.markAllAsTouched();
      return;
    }

    const dni = this.formBuscarCliente.value.dni;
    this.cargando.set(true);

    // 1. Obtenemos el cliente por DNI
    this.clienteService.buscarPorDni(dni).subscribe({
      next: (cliente) => {
        this.clienteActivo.set(cliente);

        // 2. Solicitamos las ventas de ese cliente (el id existe porque el backend lo devuelve)
        this.ventaService.obtenerPorCliente(cliente.id!).subscribe({
          next: (ventasCliente) => {
            this.modo.set('por-cliente');
            this.ventas.set(
              [...ventasCliente].sort((a, b) =>
                new Date(b.fechaVenta).getTime() - new Date(a.fechaVenta).getTime()
              )
            );
            this.cargando.set(false);

            if (ventasCliente.length === 0) {
              Swal.fire({
                icon: 'info',
                title: 'Sin historial',
                text: `${cliente.nombres} ${cliente.apellidos} aún no tiene ventas registradas.`,
              });
            }
          },
          error: () => {
            this.cargando.set(false);
            Swal.fire({ icon: 'error', title: 'Error al cargar el historial del cliente' });
          },
        });
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire({ icon: 'warning', title: 'Cliente no encontrado', text: `DNI: ${dni}` });
      },
    });
  }

  limpiarFiltro(): void {
    this.formBuscarCliente.reset();
    this.cargarTodas();
  }
}