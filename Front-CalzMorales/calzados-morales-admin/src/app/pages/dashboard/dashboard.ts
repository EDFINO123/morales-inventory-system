import {
  ChangeDetectorRef,
  Component,
  OnInit,
  OnDestroy
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/auth';
import { DashboardService } from '../../core/services/dashboard';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit, OnDestroy {

  esAdmin: boolean = true;
  idUsuarioSesion: number = 0;
  cargando: boolean = false;
  error: string = '';

  // Modelo de datos para Administrador
  datosAdmin = {
    ingresosDia: 0,
    cantidadVentas: 0,
    clientesNuevos: 0,
    productosEnAlerta: 0,
    ticketPromedio: 0,
    ventasSemanales: [] as any[],
    stockCategorias: [] as any[],
    topVendedores: [] as any[]
  };

  // Modelo de datos para Vendedor
  datosVendedor = {
    ventasMes: 0,
    comision: 0,
    paresVendidos: 0,
    productoStar: 'Sin ventas',
    mejorCliente: 'Sin registros',
    datosBarras: [] as any[],
    categoriasTop: [] as any[],
    ultimasVentasVendedor: [] as any[]
  };

  graficoPrincipal?: Chart;
  graficoSecundario?: Chart;

  constructor(
    private authService: AuthService,
    private dashboardService: DashboardService,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const sesion = this.authService.obtenerSesion();
    const rolUpper = sesion?.rol?.toUpperCase() || '';
    
    this.esAdmin = rolUpper === 'ADMINISTRADOR' || rolUpper === 'ADMIN';
    this.idUsuarioSesion = sesion?.id_usuario || 0;

    this.cargarDashboard();
  }

  ngOnDestroy(): void {
    this.destruirGraficos();
  }

  cargarDashboard(): void {
    this.cargando = true;
    this.error = '';
    this.destruirGraficos();
    this.cd.detectChanges();

    if (this.esAdmin) {
      this.cargarDatosAdmin();
    } else {
      this.cargarDatosVendedor();
    }
  }

  cargarDatosAdmin(): void {
    this.dashboardService.obtenerDashboard().subscribe({
      next: (resp: any) => {
        this.datosAdmin = resp;
        this.cargando = false;
        this.cd.detectChanges();
        setTimeout(() => this.renderizarGraficosAdmin(), 50);
      },
      error: (err: any) => {
        console.error('Error Dashboard Admin:', err);
        this.error = 'No se pudo cargar la información general del panel.';
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  cargarDatosVendedor(): void {
    this.dashboardService.obtenerDashboardVendedor(this.idUsuarioSesion).subscribe({
      next: (resp: any) => {
        this.datosVendedor = resp;
        this.cargando = false;
        this.cd.detectChanges();
        setTimeout(() => this.renderizarGraficosVendedor(), 50);
      },
      error: (err: any) => {
        console.error('Error Dashboard Vendedor:', err);
        this.error = 'No se pudo cargar el rendimiento del vendedor.';
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  destruirGraficos(): void {
    if (this.graficoPrincipal) this.graficoPrincipal.destroy();
    if (this.graficoSecundario) this.graficoSecundario.destroy();
  }

  // GRÁFICOS PARA ADMINISTRADOR
  renderizarGraficosAdmin(): void {
    const ctxVentas = document.getElementById('graficoVentas') as HTMLCanvasElement;
    if (ctxVentas) {
      const labels = this.datosAdmin.ventasSemanales.map((i: any) => i[0]);
      const data = this.datosAdmin.ventasSemanales.map((i: any) => Number(i[1]));

      this.graficoPrincipal = new Chart(ctxVentas, {
        type: 'line',
        data: {
          labels,
          datasets: [{
            label: 'Ingresos S/',
            data,
            borderColor: '#2563eb',
            backgroundColor: 'rgba(37, 99, 235, 0.1)',
            borderWidth: 3,
            fill: true,
            tension: 0.4
          }]
        },
        options: { responsive: true, maintainAspectRatio: false }
      });
    }

    const ctxStock = document.getElementById('graficoStock') as HTMLCanvasElement;
    if (ctxStock) {
      const labels = this.datosAdmin.stockCategorias.map((i: any) => i[0]);
      const data = this.datosAdmin.stockCategorias.map((i: any) => Number(i[1]));

      this.graficoSecundario = new Chart(ctxStock, {
        type: 'bar',
        data: {
          labels,
          datasets: [{
            label: 'Unidades',
            data,
            backgroundColor: '#8b5cf6',
            borderRadius: 8
          }]
        },
        options: { responsive: true, maintainAspectRatio: false }
      });
    }
  }

  // GRÁFICOS PARA VENDEDOR
  renderizarGraficosVendedor(): void {
    // 1. Rendimiento Comparativo (Línea Elegante)
    const ctxRend = document.getElementById('graficoRendimiento') as HTMLCanvasElement;
    if (ctxRend) {
      const labels = this.datosVendedor.datosBarras.map((i: any) => i[0]);
      const misVentas = this.datosVendedor.datosBarras.map((i: any) => Number(i[1]));
      const promedio = this.datosVendedor.datosBarras.map((i: any) => Number(i[2]));

      this.graficoPrincipal = new Chart(ctxRend, {
        type: 'line',
        data: {
          labels,
          datasets: [
            {
              label: 'Mis Ventas S/',
              data: misVentas,
              borderColor: '#2563eb',
              backgroundColor: 'rgba(37, 99, 235, 0.1)',
              borderWidth: 3,
              fill: true,
              tension: 0.3
            },
            {
              label: 'Meta Diaria S/',
              data: promedio,
              borderColor: '#94a3b8',
              borderWidth: 2,
              borderDash: [5, 5],
              fill: false,
              tension: 0
            }
          ]
        },
        options: { 
          responsive: true, 
          maintainAspectRatio: false,
          plugins: {
            tooltip: {
              callbacks: {
                label: function(context) {
                  let value = context.parsed.y ?? 0;
                  if (value === 0 && context.datasetIndex === 0) {
                    return ' Mis Ventas: S/ 0.00 (No vendí este día)';
                  }
                  return ` ${context.dataset.label}: S/ ${value.toFixed(2)}`;
                }
              }
            }
          }
        }
      });
    }

    // 2. Ventas por Género (Colores fijos e inteligentes: Mujeres=Rosado, Hombres=Azul, Empresas=Plomo)
    const ctxGenero = document.getElementById('graficoGenero') as HTMLCanvasElement;
    if (ctxGenero) {
      const labels = this.datosVendedor.categoriasTop.map((i: any) => i[0]);
      const data = this.datosVendedor.categoriasTop.map((i: any) => Number(i[1]));

      const backgroundColors = labels.map((label: string) => {
        const text = (label || '').toLowerCase();
        if (text.includes('mujer')) return '#ec4899';     // Rosado fijo para Mujeres
        if (text.includes('hombre')) return '#2563eb';    // Azul fijo para Hombres
        return '#64748b';                                 // Plomo fijo para Empresas / Otros
      });

      this.graficoSecundario = new Chart(ctxGenero, {
        type: 'doughnut',
        data: {
          labels,
          datasets: [{
            data,
            backgroundColor: backgroundColors
          }]
        },
        options: { responsive: true, maintainAspectRatio: false }
      });
    }
  }
}