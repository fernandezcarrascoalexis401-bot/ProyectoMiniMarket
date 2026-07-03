import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import Swal from 'sweetalert2';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css'],
})
export class RegisterComponent {

  private readonly fb          = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router      = inject(Router);

  loading = false;

  // Roles según la BD (nombre exacto + id según tu init.sql)
  readonly roles = [
    { id: 1, nombre: 'ADMIN' },
    { id: 2, nombre: 'SUPERVISOR' },
    { id: 3, nombre: 'VENTAS' },
  ];

  form: FormGroup = this.fb.group({
    nombres:   ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
    apellidos: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
    username:  ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
    password:  ['', [Validators.required, Validators.minLength(4), Validators.maxLength(100)]],
    idRol:     [null, Validators.required],
  });

  get nombres()   { return this.form.get('nombres')!; }
  get apellidos() { return this.form.get('apellidos')!; }
  get username()  { return this.form.get('username')!; }
  get password()  { return this.form.get('password')!; }
  get idRol()     { return this.form.get('idRol')!; }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;

    const payload = {
      ...this.form.value,
      idRol: Number(this.form.value.idRol),
    };

    this.authService.register(payload).subscribe({
      next: () => {
        this.loading = false;
        Swal.fire({
          icon: 'success',
          title: 'Usuario registrado',
          text: 'La cuenta fue creada correctamente.',
          timer: 2000,
          showConfirmButton: false,
        }).then(() => this.router.navigate(['/login']));
      },
      error: err => {
        this.loading = false;
        Swal.fire({
          icon: 'error',
          title: 'Error al registrar',
          text: err?.error?.message ?? 'Ocurrió un error inesperado.',
        });
      },
    });
  }
}