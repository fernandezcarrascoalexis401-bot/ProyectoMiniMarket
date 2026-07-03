import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { StockService } from '../../services/stock.service';
import { ProductoService } from '../../services/producto.service';
import { StockResponse } from '../../interfaces/stock';
import { ProductoResponse } from '../../interfaces/producto';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-stock',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './stock.component.html',
  styleUrl: './stock.component.css'
})
export class StockComponent implements OnInit {

  private readonly stockService   = inject(StockService);
  private readonly productoService = inject(ProductoService);
  private readonly fb              = inject(FormBuilder);

  // ─── Estado ────────────────────────────────────────────────────────────────
  stockList    = signal<StockResponse[]>([]);
  productos    = signal<ProductoResponse[]>([]);
  cargando     = signal(false);
  modalAbierto = signal(false);
  editando     = signal(false);
  idEditando   = signal<number | null>(null);
  busqueda     = signal('');
  umbralAlerta = signal(5);
  vistaAlertas = signal(false);

  // ─── Computed ──────────────────────────────────────────────────────────────
  stockFiltrado = computed(() => {
    const q = this.busqueda().toLowerCase();
    let lista = this.stockList();

    if (this.vistaAlertas()) {
      lista = lista.filter(s => s.cantidad <= this.umbralAlerta());
    }

    if (q) {
      lista = lista.filter(s =>
        s.producto?.nombre.toLowerCase().includes(q) ||
        s.producto?.codigoBarras.toLowerCase().includes(q) ||
        s.producto?.categoria?.nombre.toLowerCase().includes(q)
      );
    }

    return lista;
  });

  totalUnidades = computed(() =>
    this.stockList().reduce((acc, s) => acc + (s.cantidad ?? 0), 0)
  );

  totalAlertas = computed(() =>
    this.stockList().filter(s => s.cantidad <= this.umbralAlerta()).length
  );

  // ─── Form ──────────────────────────────────────────────────────────────────
  form: FormGroup = this.fb.group({
    idProducto: [null, Validators.required],
    cantidad:   [0,    [Validators.required, Validators.min(0)]]
  });

  ngOnInit(): void {
    this.cargarStock();
    this.cargarProductos();
  }

  cargarStock(): void {
    this.cargando.set(true);
    this.stockService.listar().subscribe({
      next:  data  => { this.stockList.set(data); this.cargando.set(false); },
      error: ()    => { this.cargando.set(false);
        Swal.fire('Error', 'No se pudo cargar el stock.', 'error'); }
    });
  }

  cargarProductos(): void {
    this.productoService.listar().subscribe({
      next:  data => this.productos.set(data),
      error: ()   => Swal.fire('Error', 'No se pudieron cargar los productos.', 'error')
    });
  }

  // ─── Modal ─────────────────────────────────────────────────────────────────
  abrirModalNuevo(): void {
    this.editando.set(false);
    this.idEditando.set(null);
    this.form.reset({ cantidad: 0 });
    this.modalAbierto.set(true);
  }

  abrirModalEditar(s: StockResponse): void {
    this.editando.set(true);
    this.idEditando.set(s.id);
    this.form.patchValue({
      idProducto: s.producto?.id,
      cantidad:   s.cantidad
    });
    // En edición, el producto no debe cambiar
    this.form.get('idProducto')!.disable();
    this.modalAbierto.set(true);
  }

  cerrarModal(): void {
    this.form.get('idProducto')!.enable();
    this.modalAbierto.set(false);
    this.form.reset({ cantidad: 0 });
  }

  // ─── CRUD ──────────────────────────────────────────────────────────────────
  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const raw      = this.form.getRawValue(); // incluye campos disabled
    const payload  = { idProducto: raw.idProducto, cantidad: raw.cantidad };

    if (this.editando()) {
      this.stockService.actualizar(this.idEditando()!, payload).subscribe({
        next:  () => { Swal.fire('Actualizado', 'Stock actualizado correctamente.', 'success');
                       this.cerrarModal(); this.cargarStock(); },
        error: ()  => Swal.fire('Error', 'No se pudo actualizar el stock.', 'error')
      });
    } else {
      this.stockService.crear(payload).subscribe({
        next:  () => { Swal.fire('Guardado', 'Stock registrado correctamente.', 'success');
                       this.cerrarModal(); this.cargarStock(); },
        error: ()  => Swal.fire('Error', 'No se pudo registrar el stock.', 'error')
      });
    }
  }

  ajustarCantidad(s: StockResponse, delta: number): void {
    const nueva = (s.cantidad ?? 0) + delta;
    if (nueva < 0) {
      Swal.fire('Aviso', 'La cantidad no puede ser negativa.', 'warning');
      return;
    }

    this.stockService.actualizar(s.id, { idProducto: s.producto.id, cantidad: nueva }).subscribe({
      next:  () => this.cargarStock(),
      error: ()  => Swal.fire('Error', 'No se pudo ajustar la cantidad.', 'error')
    });
  }

  eliminar(s: StockResponse): void {
    Swal.fire({
      title: '¿Eliminar stock?',
      text:  `Se eliminará el registro de stock de "${s.producto?.nombre}".`,
      icon:  'warning',
      showCancelButton:    true,
      confirmButtonColor:  '#dc3545',
      cancelButtonColor:   '#6c757d',
      confirmButtonText:   'Sí, eliminar',
      cancelButtonText:    'Cancelar'
    }).then(r => {
      if (r.isConfirmed) {
        this.stockService.eliminar(s.id).subscribe({
          next:  () => { Swal.fire('Eliminado', 'Registro de stock eliminado.', 'success');
                         this.cargarStock(); },
          error: ()  => Swal.fire('Error', 'No se pudo eliminar el registro.', 'error')
        });
      }
    });
  }

  // ─── Helpers ───────────────────────────────────────────────────────────────
  toggleAlertas(): void { this.vistaAlertas.update(v => !v); }

  setBusqueda(e: Event): void {
    this.busqueda.set((e.target as HTMLInputElement).value);
  }

  setUmbral(e: Event): void {
    const v = parseInt((e.target as HTMLInputElement).value, 10);
    if (!isNaN(v) && v >= 0) this.umbralAlerta.set(v);
  }

  getNivelClase(cantidad: number): string {
    if (cantidad === 0)                      return 'nivel-cero';
    if (cantidad <= this.umbralAlerta())     return 'nivel-bajo';
    if (cantidad <= this.umbralAlerta() * 3) return 'nivel-medio';
    return 'nivel-ok';
  }

  getNivelLabel(cantidad: number): string {
    if (cantidad === 0)                      return 'Sin stock';
    if (cantidad <= this.umbralAlerta())     return 'Stock bajo';
    if (cantidad <= this.umbralAlerta() * 3) return 'Stock medio';
    return 'Stock OK';
  }

  invalido(campo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.invalid && ctrl?.touched);
  }

  errores(campo: string, tipo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.touched && ctrl?.errors?.[tipo]);
  }

  productoYaConStock(id: number): boolean {
    return this.stockList().some(s => s.producto?.id === id);
  }
}
