import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ReporteService {

  private apiUrl = 'http://localhost:8080/api/reportes';

  constructor(private http: HttpClient) {}

  exportarVentasExcel(fechaInicio: string, fechaFin: string): Observable<Blob> {
    const params = new HttpParams()
      .set('inicio', fechaInicio)
      .set('fin', fechaFin);

    return this.http.get(`${this.apiUrl}/excel/ventas`, {
      params,
      responseType: 'blob'
    });
  }

  descargarCatalogo(tipo: 'excel' | 'pdf', ids: string, categoriaId: string, filtro: string): Observable<Blob> {
    const params = new HttpParams()
      .set('ids', ids)
      .set('categoriaId', categoriaId)
      .set('filtro', filtro);

    return this.http.get(`${this.apiUrl}/${tipo}/catalogo`, {
      params,
      responseType: 'blob'
    });
  }
}