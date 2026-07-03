import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Producto } from '../../../core/models/producto.model';
import { ProductoService } from '../../../core/services/ProductoService';

@Component({
  selector: 'app-lista-productos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="p-6 max-w-5xl mx-auto">
      <h1 class="text-2xl font-bold text-gray-800 mb-4">Productos</h1>

      <input
        [(ngModel)]="busqueda"
        (keyup.enter)="buscar()"
        type="text"
        placeholder="Buscar por nombre..."
        class="border rounded-lg px-3 py-2 w-full mb-4 focus:outline-none focus:ring-2 focus:ring-blue-400"
      />

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        @for (p of productos; track p.id) {
          <div class="bg-white rounded-xl shadow p-4 space-y-1">
            <p class="font-semibold text-gray-800">{{ p.nombre }}</p>
            <p class="text-xs text-gray-400">Código: {{ p.codigoBarras }}</p>
            <p class="text-sm text-gray-600">Venta: <span class="font-bold text-blue-700">S/ {{ p.precioVenta | number:'1.2-2' }}</span></p>
            <span
              [class]="p.activo
                ? 'inline-block text-xs bg-green-100 text-green-800 rounded px-2 py-0.5'
                : 'inline-block text-xs bg-red-100 text-red-700 rounded px-2 py-0.5'">
              {{ p.activo ? 'Activo' : 'Inactivo' }}
            </span>
          </div>
        }
      </div>
    </div>
  `,
})
export class ListaProductos implements OnInit {
  productos: Producto[] = [];
  busqueda = '';

  constructor(private productoService: ProductoService) {}

  ngOnInit(): void {
    this.productoService.listarActivos().subscribe({
      next: (data) => this.productos = data
    });
  }

  buscar(): void {
    if (!this.busqueda.trim()) {
      this.ngOnInit();
      return;
    }
    this.productoService.buscarPorNombre(this.busqueda).subscribe({
      next: (data) => this.productos = data
    });
  }
}