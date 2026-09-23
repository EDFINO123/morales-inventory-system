import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reportes.html',
  styleUrl: './reportes.css'
})
export class Reportes implements OnInit {
  fechaInicio: string = '';
  fechaFin: string = '';
  textoFiltro: string = '';
  
  ventasReporte: any[] = [];
  cargandoDatos: boolean = false;
  cargandoExcel: boolean = false;

  private apiUrl = 'http://localhost:8080/api/reportes';

  constructor(private http: HttpClient, private cd: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.seleccionarPeriodo('hoy');
  }

  seleccionarPeriodo(tipo: 'hoy' | 'semana' | 'mes'): void {
    const hoy = new Date();
    const formatoFecha = (d: Date) => d.toISOString().split('T')[0];

    if (tipo === 'hoy') {
      this.fechaInicio = formatoFecha(hoy);
      this.fechaFin = formatoFecha(hoy);
    } else if (tipo === 'semana') {
      const primerDiaSemana = new Date(hoy.setDate(hoy.getDate() - hoy.getDay() + 1));
      const ultimoDiaSemana = new Date(hoy.setDate(hoy.getDate() - hoy.getDay() + 7));
      this.fechaInicio = formatoFecha(primerDiaSemana);
      this.fechaFin = formatoFecha(ultimoDiaSemana);
    } else if (tipo === 'mes') {
      const primerDiaMes = new Date(hoy.getFullYear(), hoy.getMonth(), 1);
      const ultimoDiaMes = new Date(hoy.getFullYear(), hoy.getMonth() + 1, 0);
      this.fechaInicio = formatoFecha(primerDiaMes);
      this.fechaFin = formatoFecha(ultimoDiaMes);
    }
    this.consultarReporte();
  }

  consultarReporte(): void {
    if (!this.fechaInicio || !this.fechaFin) {
      Swal.fire('Campos requeridos', 'Debe seleccionar una fecha de inicio y de fin.', 'warning');
      return;
    }
    this.cargandoDatos = true;
    const params = new HttpParams().set('inicio', this.fechaInicio).set('fin', this.fechaFin);

    this.http.get<any[]>(`${this.apiUrl}/json/ventas`, { params }).subscribe({
      next: (data) => {
        this.ventasReporte = data;
        this.cargandoDatos = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al consultar reporte:', err);
        this.cargandoDatos = false;
        Swal.fire('Error', 'No se pudieron cargar los datos del reporte.', 'error');
      }
    });
  }

  get ventasFiltradas(): any[] {
    if (!this.textoFiltro.trim()) return this.ventasReporte;
    const termino = this.textoFiltro.toLowerCase().trim();
    return this.ventasReporte.filter(item => 
      String(item[0]).toLowerCase().includes(termino) || 
      String(item[1]).toLowerCase().includes(termino) || 
      String(item[2]).toLowerCase().includes(termino) || 
      String(item[3]).toLowerCase().includes(termino)
    );
  }

  // Métricas calculadas excluyendo ventas ANULADAS (row[5] es el estado)
  get ventasRegistradas(): any[] {
    return this.ventasFiltradas.filter(item => item[5] === 'REGISTRADA');
  }

  get totalRecaudado(): number {
    return this.ventasRegistradas.reduce((acc, item) => acc + Number(item[4] || 0), 0);
  }

  get transaccionesValidas(): number {
    return this.ventasRegistradas.length;
  }

  get ticketPromedio(): number {
    const total = this.transaccionesValidas;
    return total > 0 ? this.totalRecaudado / total : 0;
  }

  descargarReporteExcel(): void {
    this.cargandoExcel = true;
    const params = new HttpParams().set('inicio', this.fechaInicio).set('fin', this.fechaFin);
    this.http.get(`${this.apiUrl}/excel/ventas`, { params, responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Reporte_Ventas_${this.fechaInicio}_al_${this.fechaFin}.xlsx`;
        link.click();
        this.cargandoExcel = false;
        this.cd.detectChanges();
      },
      error: () => { this.cargandoExcel = false; Swal.fire('Error', 'No se pudo exportar.', 'error'); }
    });
  }
}