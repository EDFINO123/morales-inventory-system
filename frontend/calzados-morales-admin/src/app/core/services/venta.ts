import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  VentaListado,
  VentaRequest,
  VentaRespuesta
} from '../models/venta';

@Injectable({
  providedIn: 'root'
})
export class VentaService {

  private apiUrl = 'http://localhost:8080/api/ventas';

  constructor(private http: HttpClient) {}

  registrar(venta: VentaRequest): Observable<VentaRespuesta> {
    return this.http.post<VentaRespuesta>(this.apiUrl, venta);
  }

  listar(): Observable<VentaListado[]> {
    return this.http.get<VentaListado[]>(this.apiUrl);
  }

  // MÉTODO PARA DESCARGAR EL COMPROBANTE EN PDF
  descargarComprobantePdf(idVenta: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/comprobante/${idVenta}`, {
      responseType: 'blob'
    });
  }

  // NUEVO MÉTODO PARA OBTENER LAS VENTAS DEL VENDEDOR
  listarMisVentas(idUsuario: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/usuario/${idUsuario}`);
  }

  // Anula un comprobante (REGISTRADA -> ANULADA) y repone stock en el backend.
  anular(idVenta: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${idVenta}/anular`, {});
  }

}