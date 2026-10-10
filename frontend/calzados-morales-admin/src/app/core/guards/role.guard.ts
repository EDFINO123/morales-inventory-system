import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const roleGuard = (rolesPermitidos: string[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    const sesion = authService.obtenerSesion();

    if (!sesion) {
      return router.createUrlTree(['/login']);
    }

    const rolActual = (sesion.rol || '').trim().toUpperCase();

    const permitido = rolesPermitidos
      .map(rol => rol.trim().toUpperCase())
      .includes(rolActual);

    return permitido
      ? true
      : router.createUrlTree(['/admin/dashboard']);
  };
};
