import { Injectable } from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  Producto,
  ProductoImagen
} from '../models/producto';


@Injectable({
  providedIn: 'root'
})
export class ProductoService {

  private apiUrl =
    'http://localhost:8080/api/productos';


  constructor(
    private http: HttpClient
  ) {
  }


  listar(): Observable<Producto[]> {

    return this.http.get<Producto[]>(
      this.apiUrl
    );

  }


  buscarPorId(
    id: number
  ): Observable<Producto> {

    return this.http.get<Producto>(
      `${this.apiUrl}/${id}`
    );

  }


  crear(
    producto: Producto
  ): Observable<Producto> {

    return this.http.post<Producto>(
      this.apiUrl,
      producto
    );

  }


  actualizar(
    id: number,
    producto: Producto
  ): Observable<Producto> {

    return this.http.put<Producto>(
      `${this.apiUrl}/${id}`,
      producto
    );

  }


  cambiarEstado(
    id: number
  ): Observable<Producto> {

    return this.http.delete<Producto>(
      `${this.apiUrl}/${id}`
    );

  }


  subirImagen(
    idProducto: number,
    archivo: File
  ): Observable<ProductoImagen> {

    const formData =
      new FormData();


    formData.append(
      'archivo',
      archivo
    );


    return this.http.post<ProductoImagen>(
      `${this.apiUrl}/${idProducto}/imagenes`,
      formData
    );

  }


  eliminarImagen(
    idProducto: number,
    idImagen: number
  ): Observable<void> {

    return this.http.delete<void>(

      `${this.apiUrl}/${idProducto}/imagenes/${idImagen}`

    );

  }

}