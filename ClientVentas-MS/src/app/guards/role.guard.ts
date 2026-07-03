import { inject } from '@angular/core';
import { CanActivateFn, ActivatedRouteSnapshot, Router } from '@angular/router';
import { TokenService } from '../services/token.service';


export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const tokenService    = inject(TokenService);
  const router          = inject(Router);

  if (!tokenService.isAuthenticated()) {
    router.navigate(['/login']);
    return false;
  }

  const rolesPermitidos: string[] = route.data?.['roles'] ?? [];

  if (rolesPermitidos.length === 0) return true;

  if (tokenService.hasAnyRole(rolesPermitidos)) {
    return true;
  }

  router.navigate(['/unauthorized']);
  return false;
};