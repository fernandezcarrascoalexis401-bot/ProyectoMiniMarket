import { inject, Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import {
  LoginRequest,
  RegisterRequest,
  TokenResponse,
  UsuarioAdminResponse,
  UsuarioResponse,
} from '../interfaces/auth';
import { TokenService } from './token.service';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http         = inject(HttpClient);
  private readonly router       = inject(Router);
  private readonly tokenService = inject(TokenService);


  private readonly _usuario = signal<UsuarioResponse | null>(
    this.tokenService.getUsuario()
  );

  readonly usuario        = this._usuario.asReadonly();
  readonly isLogged       = computed(() => this.tokenService.isAuthenticated());
  readonly rolNombre      = computed(() => this._usuario()?.rolNombre ?? null);
  readonly nombreCompleto = computed(() => {
    const u = this._usuario();
    return u ? `${u.nombres} ${u.apellidos}` : '';
  });

  private readonly AUTH_BASE    = `${environment.apiUrl}/ms-auth/auth`;
  private readonly USUARIO_BASE = `${environment.apiUrl}/ms-auth/usuarios`;


  login(payload: LoginRequest): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>(`${this.AUTH_BASE}/login`, payload)
      .pipe(tap(res => this.handleSession(res)));
  }


  register(payload: RegisterRequest): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>(`${this.AUTH_BASE}/register`, payload);
  }

listarUsuarios(): Observable<UsuarioAdminResponse[]> {
    return this.http.get<UsuarioAdminResponse[]>(this.USUARIO_BASE);
}


  validateToken(accessToken: string): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>(`${this.AUTH_BASE}/jwt`, { accessToken })
      .pipe(tap(res => this.handleSession(res)));
  }


  findUsuarioById(id: number): Observable<UsuarioAdminResponse> {
    return this.http.get<UsuarioAdminResponse>(`${this.USUARIO_BASE}/${id}`);
  }

  // ── Helpers de rol ────────────────────────────────────────────────────────

  isAuthenticated(): boolean {
    return this.tokenService.isAuthenticated();
  }

  getToken(): string | null {
    return this.tokenService.getToken();
  }

  hasRole(role: string): boolean {
    return this.tokenService.hasRole(role);
  }

  hasAnyRole(roles: string[]): boolean {
    return this.tokenService.hasAnyRole(roles);
  }


  redirectByRole(): void {
  const rol = this.rolNombre();
  switch (rol) {
    case 'ADMIN':      this.router.navigate(['/productos']);   break;
    case 'SUPERVISOR': this.router.navigate(['/stock']);       break;
    case 'VENTAS':     this.router.navigate(['/punto-venta']); break;
    default:           this.router.navigate(['/login']);       break;
  }
}


  logout(): void {
    this.tokenService.clearSession();
    this._usuario.set(null);
    this.router.navigate(['/login']);
  }


  private handleSession(res: TokenResponse): void {
    this.tokenService.saveToken(res.accessToken);
    this.tokenService.saveUsuario(res.usuario);
    this._usuario.set(res.usuario);
  }
}