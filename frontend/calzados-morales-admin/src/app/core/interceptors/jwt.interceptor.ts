import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import Swal from 'sweetalert2';
import { AuthService } from '../services/auth';

// Evita disparar multiples avisos/redirecciones cuando varias
// peticiones fallan a la vez por una sesion expirada.
let manejandoExpiracion = false;

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.obtenerToken();

  const peticion = token
    ? req.clone({
        setHeaders: { Authorization: `Bearer ${token}` }
      })
    : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      const esLogin = req.url.includes('/login');

      if (error.status === 401 && !esLogin && !manejandoExpiracion) {
        manejandoExpiracion = true;
        authService.cerrarSesion();

        Swal.fire({
          icon: 'warning',
          title: 'Sesión expirada',
          text: 'Tu sesión expiró, vuelve a iniciar sesión.',
          timer: 2500,
          showConfirmButton: false
        }).then(() => {
          router.navigate(['/login']).finally(() => {
            manejandoExpiracion = false;
          });
        });
      } else if (error.status === 403 && !esLogin) {
        Swal.fire({
          icon: 'info',
          title: 'Sin permisos',
          text: 'No tienes permisos para realizar esta acción.',
          timer: 2500,
          showConfirmButton: false
        });
      }

      return throwError(() => error);
    })
  );
};
