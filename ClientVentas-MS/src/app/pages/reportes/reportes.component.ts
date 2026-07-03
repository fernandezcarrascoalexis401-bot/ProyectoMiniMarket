import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import Swal from 'sweetalert2';
import { VentaService } from '../../services/venta.service';
import { AuthService } from '../../services/auth.service';
import { ClienteService } from '../../services/cliente.service';
import { ProductoService } from '../../services/producto-ventas.service';
import { ResumenDiaDTO } from '../../interfaces/venta';
import { UsuarioAdminResponse } from '../../interfaces/auth';
import { ClienteDTO } from '../../interfaces/cliente';
import { ProductoDTO } from '../../interfaces/producto-ventas';
@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './reportes.component.html',
  styleUrls: ['./reportes.component.css']
})
export class ReportesComponent implements OnInit {
  private readonly ventaService = inject(VentaService);
  private readonly authService = inject(AuthService);
  private readonly clienteService = inject(ClienteService);
  private readonly productoService = inject(ProductoService);
  private readonly fb = inject(FormBuilder);

  // Señales
  readonly resumenHoy = signal<ResumenDiaDTO | null>(null);
  readonly ventasPorMetodo = signal<any[]>([]);
  readonly clientesTop = signal<any[]>([]);
  readonly productosTop = signal<any[]>([]);
  readonly ingresosFecha = signal<number | null>(null);
  readonly ingresosVendedor = signal<number | null>(null);
  readonly vendedores = signal<UsuarioAdminResponse[]>([]);
  readonly cargando = signal(false);

  // Mapas para nombres
  private clientesMap = new Map<number, string>();
  private productosMap = new Map<number, string>();

  formFiltros: FormGroup;

  constructor() {
    this.formFiltros = this.fb.group({
      inicio: ['', Validators.required],
      fin: ['', Validators.required],
      idVendedor: ['']
    });
  }

  ngOnInit(): void {
    this.cargarDatosMaestros();
  }

  cargarDatosMaestros(): void {
    this.cargando.set(true);

    // 1. Vendedores (desde ms-auth)
    this.authService.listarUsuarios().subscribe({
      next: (data) => this.vendedores.set(data),
      error: () => Swal.fire({ icon: 'error', title: 'Error al cargar vendedores' })
    });

    // 2. Clientes (desde ms-cliente)
    this.clienteService.listarTodos().subscribe({
      next: (clientes: ClienteDTO[]) => {
        clientes.forEach(c => this.clientesMap.set(c.id!, `${c.nombres} ${c.apellidos}`));
        this.cargarReportes();
      },
      error: () => {
        // Si falla, cargamos reportes sin nombres de clientes
        this.cargarReportes();
      }
    });

    // 3. Productos (desde ms-producto)
    this.productoService.listarActivos().subscribe({
      next: (productos: ProductoDTO[]) => {
        productos.forEach(p => this.productosMap.set(p.id, p.nombre));
      },
      error: () => {
        // Si falla, cargamos reportes sin nombres de productos
      }
    });
  }

  cargarReportes(): void {
    // 1. Resumen de hoy
    this.ventaService.resumenHoy().subscribe({
      next: (data) => this.resumenHoy.set(data),
      error: () => Swal.fire({ icon: 'error', title: 'Error al cargar resumen de hoy' })
    });

    // 2. Ventas por método de pago → [metodo, cantidad, total]
    this.ventaService.ventasPorMetodoPago().subscribe({
      next: (data: any[]) => {
        // Aseguramos que cada elemento tenga 3 valores
        const limpiados = data.map(item => {
          // Si el tercer valor (total) es null o undefined, lo ponemos a 0
          const total = (item[2] !== undefined && item[2] !== null) ? Number(item[2]) : 0;
          return [
            item[0] || 'DESCONOCIDO',
            item[1] || 0,
            total
          ];
        });
        this.ventasPorMetodo.set(limpiados);
      },
      error: () => Swal.fire({ icon: 'error', title: 'Error al cargar ventas por método' })
    });

    // 3. Clientes con más compras → añadir nombreCliente
    this.ventaService.clienteQueComproMas().subscribe({
      next: (data: any[]) => {
        const conNombre = data.map(item => ({
          idCliente: item.idCliente,
          totalVentas: item.totalVentas || 0,
          totalIngresos: item.totalIngresos || 0,
          nombreCliente: this.clientesMap.get(item.idCliente) || `Cliente ${item.idCliente}`
        }));
        this.clientesTop.set(conNombre);
      },
      error: () => Swal.fire({ icon: 'error', title: 'Error al cargar clientes top' })
    });

    // 4. Producto más vendido → [idProducto, cantidad, ingresos]
    this.ventaService.productoMasVendido().subscribe({
      next: (data: any[]) => {
        const conNombre = data.map(item => ({
          idProducto: item[0],
          totalVendido: item[1] || 0,
          ingresos: item[2] || 0,
          nombreProducto: this.productosMap.get(item[0]) || `Producto ${item[0]}`
        }));
        this.productosTop.set(conNombre);
      },
      error: () => Swal.fire({ icon: 'error', title: 'Error al cargar producto más vendido' })
    });

    this.cargando.set(false);
  }

  consultarIngresosPorFecha(): void {
    if (this.formFiltros.get('inicio')?.invalid || this.formFiltros.get('fin')?.invalid) {
      Swal.fire({ icon: 'warning', text: 'Selecciona un rango de fechas válido' });
      return;
    }
    const inicio = this.formFiltros.value.inicio;
    const fin = this.formFiltros.value.fin;
    this.ventaService.ingresosPorFecha(inicio, fin).subscribe({
      next: (valor) => this.ingresosFecha.set(valor),
      error: () => Swal.fire({ icon: 'error', title: 'Error al consultar ingresos por fecha' })
    });
  }

  consultarIngresosPorVendedor(): void {
    const idVendedor = this.formFiltros.value.idVendedor;
    if (!idVendedor) {
      Swal.fire({ icon: 'warning', text: 'Selecciona un vendedor' });
      return;
    }
    this.ventaService.ingresosPorVendedor(Number(idVendedor)).subscribe({
      next: (valor) => this.ingresosVendedor.set(valor),
      error: () => Swal.fire({ icon: 'error', title: 'Error al consultar ingresos por vendedor' })
    });
  }
}