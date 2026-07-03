import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import Swal from 'sweetalert2';
import { VentaService } from '../../services/venta.service';
import { VentaResponseDTO } from '../../interfaces/venta';

@Component({
  selector: 'app-finanzas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './finanzas.component.html',
  styleUrl: './finanzas.component.css'
})
export class FinanzasComponent implements OnInit {

  private readonly ventaService = inject(VentaService);
  private readonly fb           = inject(FormBuilder);

  // ── Datos ──────────────────────────────────────────────────────────────────
  readonly ventas   = signal<VentaResponseDTO[]>([]);
  readonly cargando = signal(false);

  // ── Totales calculados ──────────────────────────────────────────────────────
  readonly totalIngresos = computed(() =>
    this.ventas().reduce((acc, v) => acc + v.total, 0)
  );

  readonly totalGanancias = computed(() =>
    this.ventas().reduce((acc, v) => {
      const gananciaVenta = v.detalles.reduce((sum, d) => sum + d.ganancia, 0);
      return acc + gananciaVenta;
    }, 0)
  );

  readonly cantidadVentas = computed(() => this.ventas().length);

  // ── Filtro por fecha ────────────────────────────────────────────────────────
  formFecha: FormGroup = this.fb.group({ inicio: [''], fin: [''] });

  // ── Modal detalle de venta ──────────────────────────────────────────────────
  readonly ventaSeleccionada = signal<VentaResponseDTO | null>(null);

  ngOnInit(): void {
    this.cargarVentas();
  }

  cargarVentas(): void {
    this.cargando.set(true);
    this.ventaService.obtenerTodas().subscribe({
      next: data => {
        this.ventas.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire('Error', 'No se pudieron cargar las ventas.', 'error');
      }
    });
  }

  filtrarPorFecha(): void {
    const { inicio, fin } = this.formFecha.value;
    if (!inicio || !fin) {
      Swal.fire('Aviso', 'Selecciona un rango de fechas válido.', 'warning');
      return;
    }
    this.cargando.set(true);
    // Convertir YYYY-MM-DD a ISO DateTime: YYYY-MM-DDTHH:mm:ss
    const inicioISO = `${inicio}T00:00:00`;
    const finISO    = `${fin}T23:59:59`;

    this.ventaService.obtenerPorFecha(inicioISO, finISO).subscribe({
      next: data => {
        this.ventas.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire('Error', 'No se pudieron filtrar las ventas.', 'error');
      }
    });
  }

  limpiarFiltro(): void {
    this.formFecha.reset({ inicio: '', fin: '' });
    this.cargarVentas();
  }

  verDetalle(venta: VentaResponseDTO): void {
    this.ventaSeleccionada.set(venta);
  }

  cerrarModal(): void {
    this.ventaSeleccionada.set(null);
  }

  gananciaVenta(venta: VentaResponseDTO): number {
    return venta.detalles.reduce((sum, d) => sum + d.ganancia, 0);
  }

  margenGanancia(venta: VentaResponseDTO): number {
    const ganancia = this.gananciaVenta(venta);
    const total    = venta.total;
    return total > 0 ? (ganancia / total) * 100 : 0;
  }
}
