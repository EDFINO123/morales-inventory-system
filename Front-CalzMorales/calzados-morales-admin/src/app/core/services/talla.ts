import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Talla } from '../models/talla';

@Injectable({
  providedIn: 'root'
})
export class TallaService {

  private apiUrl =
    'http://localhost:8080/api/tallas';

  constructor(
    private http: HttpClient
  ) {
  }

  listar(): Observable<Talla[]> {

    return this.http.get<Talla[]>(
      this.apiUrl
    );

  }

  crear(
    talla: Talla
  ): Observable<Talla> {

    return this.http.post<Talla>(
      this.apiUrl,
      talla
    );

  }

  actualizar(
    id: number,
    talla: Talla
  ): Observable<Talla> {

    return this.http.put<Talla>(
      `${this.apiUrl}/${id}`,
      talla
    );

  }

  cambiarEstado(
    id: number
  ): Observable<any> {

    return this.http.delete(
      `${this.apiUrl}/${id}`
    );

  }

}