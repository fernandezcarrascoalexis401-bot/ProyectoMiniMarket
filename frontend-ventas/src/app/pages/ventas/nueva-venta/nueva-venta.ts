// src/app/pages/ventas/nueva-venta/nueva-venta.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Cliente } from '../../../core/models/cliente.model';
import { Producto } from '../../../core/models/producto.model';
import { DetalleVentaRequest, VentaRequest } from '../../../core/models/venta.model';
import { ClienteService } from '../../../core/services/ClienteService';
import { ProductoService } from '../../../core/services/ProductoService';
import { VentaService } from '../../../core/services/VentaService ';

interface ItemCarrito {
  producto:       Producto;
  cantidad:       number;
  precioUnitario: number;
  subtotal:       number;
}

@Component({
  selector: 'app-nueva-venta',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './nueva-venta.html',
})
export class NuevaVenta implements OnInit {

  // ── Cliente ────────────────────────────────────────────────────────────────
  dni            = '';
  clienteEncontrado: Cliente | null = null;
  clienteError   = '';
  buscandoCliente = false;

  // ── Producto ───────────────────────────────────────────────────────────────
  busquedaProducto = '';
  productosResultado: Producto[] = [];
  buscandoProducto   = false;

  // ── Carrito ────────────────────────────────────────────────────────────────
  carrito: ItemCarrito[] = [];

  // ── Venta ──────────────────────────────────────────────────────────────────
  metodoPago         = 'EFECTIVO';
  codigoValidacion   = '';
  idUsuarioVendedor  = 1; // esto vendrá del login cuando tengas auth
  guardando          = false;
  ventaExitosa       = false;
  ventaError         = '';

  constructor(
    private clienteService:  ClienteService,
    private productoService: ProductoService,
    private ventaService:    VentaService,
  ) {}

  ngOnInit(): void {}

  // ── Buscar cliente por DNI ─────────────────────────────────────────────────
  buscarCliente(): void {
    if (!this.dni || this.dni.length < 8) {
      this.clienteError = 'Ingresa un DNI válido (mínimo 8 dígitos)';
      return;
    }

    this.buscandoCliente  = true;
    this.clienteError     = '';
    this.clienteEncontrado = null;

    this.clienteService.buscarPorDni(this.dni).subscribe({
      next: (cliente) => {
        this.clienteEncontrado = cliente;
        this.buscandoCliente   = false;
      },
      error: () => {
        this.clienteError    = `No se encontró cliente con DNI ${this.dni}`;
        this.buscandoCliente = false;
      }
    });
  }

  limpiarCliente(): void {
    this.clienteEncontrado = null;
    this.dni               = '';
    this.clienteError      = '';
  }

  // ── Buscar producto ────────────────────────────────────────────────────────
  buscarProducto(): void {
    if (!this.busquedaProducto.trim()) return;

    this.buscandoProducto = true;
    this.productoService.buscarPorNombre(this.busquedaProducto).subscribe({
      next: (productos) => {
        this.productosResultado = productos.filter(p => p.activo);
        this.buscandoProducto   = false;
      },
      error: () => { this.buscandoProducto = false; }
    });
  }

  // ── Carrito ────────────────────────────────────────────────────────────────
  agregarAlCarrito(producto: Producto): void {
    const existente = this.carrito.find(i => i.producto.id === producto.id);

    if (existente) {
      existente.cantidad++;
      existente.subtotal = existente.cantidad * existente.precioUnitario;
    } else {
      this.carrito.push({
        producto,
        cantidad:       1,
        precioUnitario: producto.precioVenta,
        subtotal:       producto.precioVenta,
      });
    }

    this.productosResultado = [];
    this.busquedaProducto   = '';
  }

  actualizarCantidad(item: ItemCarrito, nuevaCantidad: number): void {
    if (nuevaCantidad < 1) { this.quitarDelCarrito(item); return; }
    item.cantidad = nuevaCantidad;
    item.subtotal = item.cantidad * item.precioUnitario;
  }

  quitarDelCarrito(item: ItemCarrito): void {
    this.carrito = this.carrito.filter(i => i !== item);
  }

  get total(): number {
    return this.carrito.reduce((acc, i) => acc + i.subtotal, 0);
  }

  // ── Registrar venta ────────────────────────────────────────────────────────
  registrarVenta(): void {
    if (!this.clienteEncontrado) {
      this.ventaError = 'Debes buscar y seleccionar un cliente por DNI.';
      return;
    }
    if (this.carrito.length === 0) {
      this.ventaError = 'Agrega al menos un producto al carrito.';
      return;
    }

    this.guardando  = true;
    this.ventaError = '';

    const detalles: DetalleVentaRequest[] = this.carrito.map(i => ({
      idProducto:     i.producto.id,
      cantidad:       i.cantidad,
      precioUnitario: i.precioUnitario,
    }));

    const request: VentaRequest = {
      idCliente:         this.clienteEncontrado.id,
      clienteNuevo:      null,
      idUsuarioVendedor: this.idUsuarioVendedor,
      metodoPago:        this.metodoPago,
      codigoValidacion:  this.codigoValidacion,
      total:             this.total,
      detalles,
    };

    this.ventaService.crear(request).subscribe({
      next: () => {
        this.ventaExitosa = true;
        this.guardando    = false;
        this.carrito      = [];
        this.clienteEncontrado = null;
        this.dni          = '';
        setTimeout(() => this.ventaExitosa = false, 4000);
      },
      error: (err) => {
        this.ventaError = err?.error?.error || 'Error al registrar la venta.';
        this.guardando  = false;
      }
    });
  }
}