import {
  ChangeDetectorRef,
  Component
} from '@angular/core';

import {
  CommonModule
} from '@angular/common';

import {
  FormsModule
} from '@angular/forms';

import {
  Router
} from '@angular/router';

import {
  AuthService
} from '../../core/services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  usuario = '';
  clave = '';
  mensaje = '';
  cargando = false;
  mostrarClave = false; // 👈 Maneja la visibilidad de la clave

  constructor(
    private authService: AuthService,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {}

  ingresar(): void {
    if (!this.usuario.trim() || !this.clave.trim()) {
      this.mensaje = 'Ingrese usuario y contraseña.';
      this.cd.detectChanges();
      return;
    }

    this.cargando = true;
    this.mensaje = '';
    this.cd.detectChanges();

    this.authService.login({
      usuario: this.usuario.trim(),
      clave: this.clave
    }).subscribe({
      next: (respuesta) => {
        this.authService.guardarSesion(respuesta);
        this.cargando = false;
        this.cd.detectChanges();
        this.router.navigate(['/admin/dashboard']);
      },
      error: (error) => {
        console.error('Error login:', error);

        if (error.status === 401) {
          this.mensaje = 'Usuario o contraseña incorrectos.';
        } else if (error.status === 403) {
          this.mensaje = 'El usuario está desactivado.';
        } else {
          this.mensaje = 'No se pudo iniciar sesión. Verifique la conexión.';
        }

        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }
}