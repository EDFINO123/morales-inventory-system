import { Injectable } from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  LoginRequest,
  UsuarioSesion
} from '../models/auth';


@Injectable({
  providedIn: 'root'
})
export class AuthService {


  private apiUrl =
    'http://localhost:8080/api/usuarios/login';


  constructor(
    private http: HttpClient
  ) {
  }


  login(
    datos: LoginRequest
  ): Observable<UsuarioSesion> {

    return this.http
      .post<UsuarioSesion>(
        this.apiUrl,
        datos
      );

  }


  guardarSesion(
    usuario: UsuarioSesion
  ): void {

    localStorage.setItem(
      'usuarioSesion',
      JSON.stringify(usuario)
    );

  }


  obtenerSesion():
    UsuarioSesion | null {

    const datos =
      localStorage.getItem(
        'usuarioSesion'
      );


    if (!datos) {

      return null;

    }


    return JSON.parse(
      datos
    );

  }


  obtenerToken(): string | null {

    return this.obtenerSesion()?.token ?? null;

  }


  // Decodifica el JWT y valida su fecha de expiracion (exp).
  // Devuelve true si el token no existe, esta malformado o ya expiro.
  tokenExpirado(): boolean {

    const token = this.obtenerToken();


    if (!token) {

      return true;

    }


    try {

      const partes = token.split('.');


      if (partes.length !== 3) {

        return true;

      }


      const base64Url = partes[1]
        .replace(/-/g, '+')
        .replace(/_/g, '/');

      const base64 = base64Url
        .padEnd(
          base64Url.length + (4 - base64Url.length % 4) % 4,
          '='
        );


      const payload = JSON.parse(
        atob(base64)
      );


      if (!payload || typeof payload.exp !== 'number') {

        return false;

      }


      return Date.now() >= payload.exp * 1000;

    } catch {

      return true;

    }

  }


  estaLogueado(): boolean {

    return (
      this.obtenerSesion() !== null &&
      !this.tokenExpirado()
    );

  }


  esAdmin(): boolean {

    const sesion =
      this.obtenerSesion();

    return this.normalizarRol(
      sesion?.rol
    ) === 'ADMINISTRADOR';

  }


  esVendedor(): boolean {

    const sesion =
      this.obtenerSesion();

    return this.normalizarRol(
      sesion?.rol
    ) === 'VENDEDOR';

  }


  private normalizarRol(
    rol?: string | null
  ): string {

    return (rol || '')
      .trim()
      .toUpperCase();

  }


  cerrarSesion(): void {

    localStorage.removeItem(
      'usuarioSesion'
    );

  }

}