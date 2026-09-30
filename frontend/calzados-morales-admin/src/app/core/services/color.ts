import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Color } from '../models/color';

@Injectable({
  providedIn: 'root'
})
export class ColorService {

  private apiUrl =
    'http://localhost:8080/api/colores';

  constructor(
    private http: HttpClient
  ) {
  }

  listar(): Observable<Color[]> {

    return this.http.get<Color[]>(
      this.apiUrl
    );

  }

  crear(
    color: Color
  ): Observable<Color> {

    return this.http.post<Color>(
      this.apiUrl,
      color
    );

  }

  actualizar(
    id: number,
    color: Color
  ): Observable<Color> {

    return this.http.put<Color>(
      `${this.apiUrl}/${id}`,
      color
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