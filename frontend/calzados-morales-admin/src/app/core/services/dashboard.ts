import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DashboardAdmin } from '../models/dashboard';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {

  // Ajusta la URL según tu entorno (normalmente http://localhost:8080/api/dashboard)
  private apiUrl = 'http://localhost:8080/api/dashboard';
  private ventasUrl = 'http://localhost:8080/api/ventas';
  private reportesUrl = 'http://localhost:8080/api/reportes';

  constructor(private http: HttpClient) {}

  // Consume GET /api/dashboard/admin
  obtenerDashboard(): Observable<DashboardAdmin> {
    return this.http.get<DashboardAdmin>(`${this.apiUrl}/admin`);
  }

  // Consume GET /api/dashboard/vendedor/{idUsuario}
  obtenerDashboardVendedor(idUsuario: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/vendedor/${idUsuario}`);
  }

  // Últimas ventas (ordenadas DESC por fecha en el backend)
  obtenerUltimasVentas(): Observable<any[]> {
    return this.http.get<any[]>(`${this.ventasUrl}/consulta`);
  }

  // Stock valorizado por variante [id_producto, producto, categoria, color, talla, stock, precioUnit, valorTotal, indicador]
  obtenerStockValorizado(): Observable<any[]> {
    return this.http.get<any[]>(`${this.reportesUrl}/json/stock-valorizado`);
  }

  // Rotación de productos [id_producto, producto, categoria, color, precio, paresVendidos, clasificacion]
  obtenerRotacion(): Observable<any[]> {
    return this.http.get<any[]>(`${this.reportesUrl}/json/rotacion-productos`);
  }
}