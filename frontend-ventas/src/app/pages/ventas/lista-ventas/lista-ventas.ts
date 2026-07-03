import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { VentaResponse } from '../../../core/models/venta.model';
import { VentaService } from '../../../core/services/VentaService ';

@Component({
  selector: 'app-lista-ventas',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="p-6 max-w-5xl mx-auto">
      <h1 class="text-2xl font-bold text-gray-800 mb-6">Historial de Ventas</h1>

      @if (cargando) {
        <p class="text-gray-500">Cargando ventas...</p>
      }

      @if (!cargando && ventas.length === 0) {
        <p class="text-gray-400 text-center py-12">No hay ventas registradas.</p>
      }

      @for (venta of ventas; track venta.id) {
        <div class="bg-white rounded-xl shadow p-4 mb-3 flex justify-between items-center">
          <div>
            <p class="font-semibold text-gray-800">#{{ venta.id }} — {{ venta.nombreCliente }}</p>
            <p class="text-sm text-gray-500">
              {{ venta.fechaVenta | date:'dd/MM/yyyy HH:mm' }} | {{ venta.metodoPago }}
            </p>
          </div>
          <span class="text-blue-700 font-bold text-lg">
            S/ {{ venta.total | number:'1.2-2' }}
          </span>
        </div>
      }
    </div>
  `,
})
export class ListaVentas implements OnInit {
  ventas: VentaResponse[] = [];
  cargando = true;

  constructor(private ventaService: VentaService) {}

  ngOnInit(): void {
    this.ventaService.listarTodas().subscribe({
      next: (data) => { this.ventas = data; this.cargando = false; },
      error: () => { this.cargando = false; }
    });
  }
}