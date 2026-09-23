import { Injectable } from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  PersonaJuridica
} from '../models/persona-juridica';


@Injectable({
  providedIn: 'root'
})
export class PersonaJuridicaService {

  private apiUrl =
    'http://localhost:8080/api/personas-juridicas';


  constructor(
    private http: HttpClient
  ) {
  }


  listar():
    Observable<PersonaJuridica[]> {

    return this.http
      .get<PersonaJuridica[]>(
        this.apiUrl
      );

  }


  buscarPorId(
    id: number
  ): Observable<PersonaJuridica> {

    return this.http
      .get<PersonaJuridica>(
        `${this.apiUrl}/${id}`
      );

  }


  crear(
    persona: PersonaJuridica
  ): Observable<PersonaJuridica> {

    return this.http
      .post<PersonaJuridica>(
        this.apiUrl,
        persona
      );

  }


  actualizar(
    id: number,
    persona: PersonaJuridica
  ): Observable<PersonaJuridica> {

    return this.http
      .put<PersonaJuridica>(
        `${this.apiUrl}/${id}`,
        persona
      );

  }


  cambiarEstado(
    id: number
  ): Observable<PersonaJuridica> {

    return this.http
      .delete<PersonaJuridica>(
        `${this.apiUrl}/${id}`
      );

  }

}