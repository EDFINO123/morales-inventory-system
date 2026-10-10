import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const sesion = authService.obtenerSesion() as any;
  const token = sesion?.token;

  if (token) {
    const clon = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` }
    });
    return next(clon);
  }

  return next(req);
};