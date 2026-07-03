import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup,
} from '@angular/forms';
import Swal from 'sweetalert2';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
})
export class LoginComponent {

  private readonly fb          = inject(FormBuilder);
  private readonly authService = inject(AuthService);

  loading      = false;
  showPassword = false;

  form: FormGroup = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    password: ['', [Validators.required, Validators.minLength(4)]],
  });

  get username() { return this.form.get('username')!; }
  get password() { return this.form.get('password')!; }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;

    this.authService.login(this.form.value).subscribe({
      next: res => {
        this.loading = false;
        Swal.fire({
          icon: 'success',
          title: `Bienvenido, ${res.usuario.nombres}`,
          html: `Rol: <strong>${res.usuario.rolNombre}</strong>`,
          timer: 1600,
          showConfirmButton: false,
        }).then(() => this.authService.redirectByRole());
      },
      error: err => {
        this.loading = false;
        Swal.fire({
          icon: 'error',
          title: 'Acceso denegado',
          text: err?.error?.message ?? 'Usuario o contraseña incorrectos.',
        });
      },
    });
  }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }
}