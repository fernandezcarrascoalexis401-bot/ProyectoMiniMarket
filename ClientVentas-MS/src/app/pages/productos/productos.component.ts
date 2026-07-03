import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ProductoService } from '../../services/producto.service';
import { CategoriaService } from '../../services/categoria.service';
import { ProductoResponse } from '../../interfaces/producto';
import { CategoriaResponse } from '../../interfaces/categoria';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './productos.component.html',
  styleUrl: './productos.component.css'
})
export class ProductosComponent implements OnInit {

  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly fb = inject(FormBuilder);

  productos = signal<ProductoResponse[]>([]);
  categorias = signal<CategoriaResponse[]>([]);
  cargando = signal(false);
  modalAbierto = signal(false);
  editando = signal(false);
  idEditando = signal<number | null>(null);
  busqueda = signal('');
  soloActivos = signal(false);

  previewUrl = signal<string>('');

  form: FormGroup = this.fb.group({
    idCategoria: [null, Validators.required],
    nombre:      ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    precioCompra:['', [Validators.required, Validators.min(0)]],
    precioVenta: ['', [Validators.required, Validators.min(0)]],
    urlImagen:   ['', Validators.required],
    activo:      [true]
  });

  ngOnInit(): void {
    this.cargarCategorias();
    this.cargarProductos();

    // Preview automático al cambiar URL
    this.form.get('urlImagen')!.valueChanges.subscribe(v => {
      this.previewUrl.set(v || '');
    });
  }

  cargarProductos(): void {
    this.cargando.set(true);
    this.productoService.listar().subscribe({
      next: data => { this.productos.set(data); this.cargando.set(false); },
      error: () => { this.cargando.set(false); Swal.fire('Error', 'No se pudieron cargar los productos.', 'error'); }
    });
  }

  cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: data => this.categorias.set(data),
      error: () => Swal.fire('Error', 'No se pudieron cargar las categorías.', 'error')
    });
  }

  get productosFiltrados(): ProductoResponse[] {
    let lista = this.productos();
    if (this.soloActivos()) lista = lista.filter(p => p.activo);
    const q = this.busqueda().toLowerCase();
    if (q) lista = lista.filter(p =>
      p.nombre.toLowerCase().includes(q) ||
      p.codigoBarras.toLowerCase().includes(q) ||
      p.categoria?.nombre.toLowerCase().includes(q)
    );
    return lista;
  }

  abrirModalNuevo(): void {
    this.editando.set(false);
    this.idEditando.set(null);
    this.previewUrl.set('');
    this.form.reset({ activo: true });
    this.modalAbierto.set(true);
  }

  abrirModalEditar(p: ProductoResponse): void {
    this.editando.set(true);
    this.idEditando.set(p.id);
    this.previewUrl.set(p.urlImagen || '');
    this.form.patchValue({
      idCategoria: p.categoria?.id,
      nombre:      p.nombre,
      precioCompra:p.precioCompra,
      precioVenta: p.precioVenta,
      urlImagen:   p.urlImagen,
      activo:      p.activo
    });
    this.modalAbierto.set(true);
  }

  cerrarModal(): void {
    this.modalAbierto.set(false);
    this.previewUrl.set('');
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const payload = this.form.value;

    if (this.editando()) {
      this.productoService.actualizar(this.idEditando()!, payload).subscribe({
        next: () => { Swal.fire('Actualizado', 'Producto actualizado correctamente.', 'success'); this.cerrarModal(); this.cargarProductos(); },
        error: () => Swal.fire('Error', 'No se pudo actualizar el producto.', 'error')
      });
    } else {
      this.productoService.crear(payload).subscribe({
        next: () => { Swal.fire('Guardado', 'Producto creado correctamente.', 'success'); this.cerrarModal(); this.cargarProductos(); },
        error: () => Swal.fire('Error', 'No se pudo crear el producto.', 'error')
      });
    }
  }

  cambiarEstado(p: ProductoResponse): void {
    const accion = p.activo ? 'desactivar' : 'activar';
    Swal.fire({
      title: `¿${accion.charAt(0).toUpperCase() + accion.slice(1)} producto?`,
      text: `"${p.nombre}" será ${p.activo ? 'desactivado' : 'activado'}.`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, confirmar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#0d6efd'
    }).then(r => {
      if (r.isConfirmed) {
        this.productoService.cambiarEstado(p.id, !p.activo).subscribe({
          next: () => { Swal.fire('Listo', `Producto ${p.activo ? 'desactivado' : 'activado'}.`, 'success'); this.cargarProductos(); },
          error: () => Swal.fire('Error', 'No se pudo cambiar el estado.', 'error')
        });
      }
    });
  }

  eliminar(p: ProductoResponse): void {
    Swal.fire({
      title: '¿Eliminar producto?',
      text: `Se eliminará "${p.nombre}" permanentemente.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar'
    }).then(r => {
      if (r.isConfirmed) {
        this.productoService.eliminar(p.id).subscribe({
          next: () => { Swal.fire('Eliminado', 'Producto eliminado.', 'success'); this.cargarProductos(); },
          error: () => Swal.fire('Error', 'No se pudo eliminar el producto.', 'error')
        });
      }
    });
  }

  toggleSoloActivos(): void { this.soloActivos.update(v => !v); }
  setBusqueda(e: Event): void { this.busqueda.set((e.target as HTMLInputElement).value); }

  errores(campo: string, tipo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.touched && ctrl?.errors?.[tipo]);
  }

  invalido(campo: string): boolean {
    const ctrl = this.form.get(campo);
    return !!(ctrl?.invalid && ctrl?.touched);
  }
}
