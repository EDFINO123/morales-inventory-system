import { Injectable } from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  PersonaNatural
} from '../models/persona-natural';


@Injectable({
  providedIn: 'root'
})
export class PersonaNaturalService {

  private apiUrl =
    'http://localhost:8080/api/personas-naturales';


  constructor(
    private http: HttpClient
  ) {
  }


  listar():
    Observable<PersonaNatural[]> {

    return this.http
      .get<PersonaNatural[]>(
        this.apiUrl
      );

  }


  buscarPorId(
    id: number
  ): Observable<PersonaNatural> {

    return this.http
      .get<PersonaNatural>(
        `${this.apiUrl}/${id}`
      );

  }


  crear(
    persona: PersonaNatural
  ): Observable<PersonaNatural> {

    return this.http
      .post<PersonaNatural>(
        this.apiUrl,
        persona
      );

  }


  actualizar(
    id: number,
    persona: PersonaNatural
  ): Observable<PersonaNatural> {

    return this.http
      .put<PersonaNatural>(
        `${this.apiUrl}/${id}`,
        persona
      );

  }


  cambiarEstado(
    id: number
  ): Observable<PersonaNatural> {

    return this.http
      .delete<PersonaNatural>(
        `${this.apiUrl}/${id}`
      );

  }

}