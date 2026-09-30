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

  constructor(private http: HttpClient) {}

  // Consume GET /api/dashboard/admin
  obtenerDashboard(): Observable<DashboardAdmin> {
    return this.http.get<DashboardAdmin>(`${this.apiUrl}/admin`);
  }

  // Consume GET /api/dashboard/vendedor/{idUsuario}
  obtenerDashboardVendedor(idUsuario: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/vendedor/${idUsuario}`);
  }
}