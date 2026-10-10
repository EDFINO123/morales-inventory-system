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


  estaLogueado(): boolean {

    return (
      this.obtenerSesion() !== null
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