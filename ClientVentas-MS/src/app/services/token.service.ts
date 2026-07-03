import { Injectable } from '@angular/core';
import { JwtPayload, UsuarioResponse } from '../interfaces/auth';

const TOKEN_KEY   = 'auth_token';
const USUARIO_KEY = 'auth_usuario';

@Injectable({ providedIn: 'root' })
export class TokenService {


  saveToken(token: string): void {
    localStorage.setItem(TOKEN_KEY, token);
  }

  saveUsuario(usuario: UsuarioResponse): void {
    localStorage.setItem(USUARIO_KEY, JSON.stringify(usuario));
  }


  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getUsuario(): UsuarioResponse | null {
    const raw = localStorage.getItem(USUARIO_KEY);
    try {
      return raw ? (JSON.parse(raw) as UsuarioResponse) : null;
    } catch {
      return null;
    }
  }

  getRol(): string | null {
    return this.getUsuario()?.rolNombre ?? null;
  }


  isAuthenticated(): boolean {
    const token = this.getToken();
    if (!token) return false;
    return !this.isTokenExpired(token);
  }

  isTokenExpired(token: string): boolean {
    try {
      const payload = this.decodePayload(token);
      return payload.exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }

  hasRole(role: string): boolean {
    return this.getRol() === role;
  }

  hasAnyRole(roles: string[]): boolean {
    const rol = this.getRol();
    return rol ? roles.includes(rol) : false;
  }


  decodePayload(token: string): JwtPayload {
    const base64Url = token.split('.')[1];
    // Normalizar base64url a base64 estándar
    const base64 = base64Url
      .replace(/-/g, '+')
      .replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(jsonPayload) as JwtPayload;
  }


  clearSession(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USUARIO_KEY);
    localStorage.clear();
  }
}