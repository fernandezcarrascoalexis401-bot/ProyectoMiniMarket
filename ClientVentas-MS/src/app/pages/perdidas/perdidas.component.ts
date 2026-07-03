import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import Swal from 'sweetalert2';
import { ProductoDaniadoService } from '../../services/producto-daniado.service';
import {
  ProductoDaniadoResponse,
  ProductoDaniadoResumen
} from '../../interfaces/producto-daniado';

@Component({
  selector: 'app-perdidas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './perdidas.component.html',
  styleUrl: './perdidas.component.css'
})
export class PerdidasComponent implements OnInit {

  private readonly service = inject(ProductoDaniadoService);
  private readonly fb      = inject(FormBuilder);

  // ── Datos ──────────────────────────────────────────────────────────────────
  readonly reportes   = signal<ProductoDaniadoResponse[]>([]);
  readonly resumenes  = signal<ProductoDaniadoResumen[]>([]);
  readonly cargando   = signal(false);

  // ── Filtro por fecha ────────────────────────────────────────────────────────
  formFecha: FormGroup = this.fb.group({ inicio: [''], fin: [''] });

  // ── Totales calculados ──────────────────────────────────────────────────────
  readonly totalUnidadesDaniadas = computed(() =>
    this.reportes().reduce((acc, r) => acc + r.cantidad, 0)
  );

  readonly totalPerdidaSoles = computed(() =>
    this.reportes().reduce((acc, r) => {
      const precio = r.producto?.precioCompra ?? 0;
      return acc + precio * r.cantidad;
    }, 0)
  );

  // ── Modal detalle ───────────────────────────────────────────────────────────
  readonly reporteSeleccionado = signal<ProductoDaniadoResponse | null>(null);

  ngOnInit(): void {
    this.cargarTodo();
  }

  cargarTodo(): void {
    this.cargando.set(true);

    this.service.listar().subscribe({
      next: data => {
        this.reportes.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire('Error', 'No se pudieron cargar los reportes de daños.', 'error');
      }
    });

    this.service.resumenPorProducto().subscribe({
      next: data => this.resumenes.set(data),
      error: () => {}   // el resumen es opcional, no bloquea
    });
  }

  filtrarPorFecha(): void {
    const { inicio, fin } = this.formFecha.value;
    if (!inicio || !fin) {
      Swal.fire('Aviso', 'Selecciona un rango de fechas válido.', 'warning');
      return;
    }
    this.cargando.set(true);
    this.service.buscarPorRangoFecha(inicio, fin).subscribe({
      next: data => {
        this.reportes.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire('Error', 'No se pudieron filtrar los reportes.', 'error');
      }
    });
  }

  limpiarFiltro(): void {
    this.formFecha.reset({ inicio: '', fin: '' });
    this.cargarTodo();
  }

  verDetalle(reporte: ProductoDaniadoResponse): void {
    this.reporteSeleccionado.set(reporte);
  }

  cerrarModal(): void {
    this.reporteSeleccionado.set(null);
  }
}
