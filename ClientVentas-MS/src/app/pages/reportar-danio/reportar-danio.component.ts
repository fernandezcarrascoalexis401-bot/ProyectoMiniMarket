import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import Swal from 'sweetalert2';
import { ProductoService } from '../../services/producto.service';
import { StockService } from '../../services/stock.service';
import { ProductoDaniadoService } from '../../services/producto-daniado.service';
import { AuthService } from '../../services/auth.service';
import { ProductoResponse } from '../../interfaces/producto';
import { StockResponse } from '../../interfaces/stock';

@Component({
  selector: 'app-reportar-danio',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './reportar-danio.component.html',
  styleUrl: './reportar-danio.component.css'
})
export class ReportarDanioComponent implements OnInit {

  private readonly productoService = inject(ProductoService);
  private readonly stockService = inject(StockService);
  private readonly productoDaniadoService = inject(ProductoDaniadoService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  productos = signal<ProductoResponse[]>([]);
  cargandoProductos = signal(false);
  stockActual = signal<StockResponse | null>(null);
  cargandoStock = signal(false);
  guardando = signal(false);

  form: FormGroup = this.fb.group({
    idProducto: [null, Validators.required],
    cantidad: [null, [Validators.required, Validators.min(1)]],
    justificacion: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(500)]]
  });

  ngOnInit(): void {
    this.cargarProductos();
    this.form.get('idProducto')!.valueChanges.subscribe(idProducto => {
      this.onCambioProducto(idProducto);
    });
  }

  cargarProductos(): void {
    this.cargandoProductos.set(true);
    this.productoService.listarActivos().subscribe({
      next: data => {
        this.productos.set(data);
        this.cargandoProductos.set(false);
      },
      error: () => {
        this.cargandoProductos.set(false);
        Swal.fire('Error', 'No se pudieron cargar los productos.', 'error');
      }
    });
  }

  onCambioProducto(idProducto: number | null): void {
    this.stockActual.set(null);
    this.form.get('cantidad')!.setValue(null);

    if (idProducto === null) {
      return;
    }

    this.cargandoStock.set(true);
    this.stockService.buscarPorProducto(idProducto).subscribe({
      next: stock => {
        this.stockActual.set(stock);
        this.cargandoStock.set(false);
      },
      error: () => {
        this.cargandoStock.set(false);
        this.stockActual.set(null);
        Swal.fire('Aviso', 'Este producto no tiene stock registrado.', 'warning');
      }
    });
  }

  get productoSeleccionado(): ProductoResponse | undefined {
    const idProducto = this.form.get('idProducto')!.value;
    return this.productos().find(p => p.id === idProducto);
  }

  invalido(campo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.invalid && ctrl?.touched);
  }

  errores(campo: string, tipo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.touched && ctrl?.errors?.[tipo]);
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const stock = this.stockActual();
    const cantidadIngresada = Number(this.form.value.cantidad);

    if (stock === null) {
      Swal.fire('Error', 'No hay stock registrado para este producto.', 'error');
      return;
    }

    if (cantidadIngresada > stock.cantidad) {
      Swal.fire(
        'Cantidad inválida',
        `Solo hay ${stock.cantidad} unidades disponibles en stock.`,
        'warning'
      );
      return;
    }

    const idUsuarioAdmin = this.authService.usuario()?.id;

    if (!idUsuarioAdmin) {
      Swal.fire('Error', 'Sesión inválida. Vuelve a iniciar sesión.', 'error');
      return;
    }

    const nombreProducto = this.productoSeleccionado?.nombre ?? 'el producto';

    Swal.fire({
      title: '¿Confirmar reporte?',
      html: `Se descontarán <strong>${cantidadIngresada}</strong> unidad(es) de<br><strong>${nombreProducto}</strong> del stock.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, reportar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#dc3545'
    }).then(resultado => {
      if (resultado.isConfirmed) {
        this.enviarReporte(idUsuarioAdmin);
      }
    });
  }

  private enviarReporte(idUsuarioAdmin: number): void {
    this.guardando.set(true);

    const payload = {
      idProducto: this.form.value.idProducto,
      idUsuarioAdmin,
      cantidad: Number(this.form.value.cantidad),
      justificacion: this.form.value.justificacion
    };

    this.productoDaniadoService.registrar(payload).subscribe({
      next: () => {
        this.guardando.set(false);
        Swal.fire('Registrado', 'El producto dañado fue reportado y el stock actualizado.', 'success');
        this.form.reset();
        this.stockActual.set(null);
      },
      error: err => {
        this.guardando.set(false);
        const mensaje = typeof err.error === 'string' ? err.error : 'No se pudo registrar el reporte.';
        Swal.fire('Error', mensaje, 'error');
      }
    });
  }
}