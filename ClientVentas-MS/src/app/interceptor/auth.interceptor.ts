import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { TokenService } from '../services/token.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const tokenService = inject(TokenService);
  const router       = inject(Router);
  const token        = tokenService.getToken();

  // Si no hay token y la ruta no es de auth, redirigir al login
  if (!token && !req.url.includes('/ms-auth/auth')) {
    router.navigate(['/login']);
    return throwError(() => new Error('Sin token de autenticación'));
  }

  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {
      // 401 = no autorizado, 400 del gateway = token inválido/expirado
      // Solo redirigir al login si el token está realmente expirado
      if (err.status === 401) {
        tokenService.clearSession();
        router.navigate(['/login']);
      }
      // 400 del gateway: NO redirigir, solo propagar el error
      // para que el componente lo maneje con su propio Swal
      return throwError(() => err);
    })
  );
};