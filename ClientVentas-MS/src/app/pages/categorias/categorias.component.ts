import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import Swal from 'sweetalert2';
import { CategoriaService } from '../../services/categoria.service';
import { CategoriaResponse } from '../../interfaces/categoria';

@Component({
  selector: 'app-categorias',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './categorias.component.html',
  styleUrl: './categorias.component.css'
})
export class CategoriasComponent implements OnInit {

  private readonly categoriaService = inject(CategoriaService);
  private readonly fb = inject(FormBuilder);

  categorias = signal<CategoriaResponse[]>([]);
  cargando = signal(false);
  modalAbierto = signal(false);
  editando = signal(false);
  idEditando = signal<number | null>(null);
  busqueda = signal('');

  form: FormGroup = this.fb.group({
    nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(60)]]
  });

  ngOnInit(): void {
    this.cargarCategorias();
  }

  cargarCategorias(): void {
    this.cargando.set(true);
    this.categoriaService.listar().subscribe({
      next: data => {
        this.categorias.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        Swal.fire('Error', 'No se pudo cargar las categorías.', 'error');
      }
    });
  }

  get categoriasFiltradas(): CategoriaResponse[] {
    const q = this.busqueda().toLowerCase();
    return this.categorias().filter(c => c.nombre.toLowerCase().includes(q));
  }

  abrirModalNuevo(): void {
    this.editando.set(false);
    this.idEditando.set(null);
    this.form.reset();
    this.modalAbierto.set(true);
  }

  abrirModalEditar(cat: CategoriaResponse): void {
    this.editando.set(true);
    this.idEditando.set(cat.id);
    this.form.patchValue({ nombre: cat.nombre });
    this.modalAbierto.set(true);
  }

  cerrarModal(): void {
    this.modalAbierto.set(false);
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = this.form.value;

    if (this.editando()) {
      this.categoriaService.actualizar(this.idEditando()!, payload).subscribe({
        next: () => {
          Swal.fire('Actualizado', 'Categoría actualizada correctamente.', 'success');
          this.cerrarModal();
          this.cargarCategorias();
        },
        error: () => Swal.fire('Error', 'No se pudo actualizar la categoría.', 'error')
      });
    } else {
      this.categoriaService.crear(payload).subscribe({
        next: () => {
          Swal.fire('Guardado', 'Categoría creada correctamente.', 'success');
          this.cerrarModal();
          this.cargarCategorias();
        },
        error: () => Swal.fire('Error', 'No se pudo crear la categoría.', 'error')
      });
    }
  }

  eliminar(cat: CategoriaResponse): void {
    Swal.fire({
      title: '¿Eliminar categoría?',
      text: `Se eliminará "${cat.nombre}" permanentemente.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar'
    }).then(result => {
      if (result.isConfirmed) {
        this.categoriaService.eliminar(cat.id).subscribe({
          next: () => {
            Swal.fire('Eliminado', 'Categoría eliminada.', 'success');
            this.cargarCategorias();
          },
          error: () => Swal.fire('Error', 'No se pudo eliminar la categoría.', 'error')
        });
      }
    });
  }

  get nombreInvalido(): boolean {
    const ctrl = this.form.get('nombre');
    return !!(ctrl?.invalid && ctrl?.touched);
  }

  setBusqueda(event: Event): void {
    this.busqueda.set((event.target as HTMLInputElement).value);
  }
}
