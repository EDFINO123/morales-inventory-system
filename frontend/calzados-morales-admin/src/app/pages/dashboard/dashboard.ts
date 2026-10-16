import {
  ChangeDetectorRef,
  Component,
  OnInit,
  OnDestroy
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth';
import { DashboardService } from '../../core/services/dashboard';
import { Chart, registerables } from 'chart.js';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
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

  // Datos auxiliares (endpoints reales reutilizados)
  totalProductosActivos: number = 0;
  sinStock: number = 0;
  stockCritico: number = 0;
  estancados: number = 0;
  ultimasVentas: any[] = [];

  // Helpers de vista (rediseño admin)
  get totalStock(): number {
    return (this.datosAdmin.stockCategorias || [])
      .reduce((suma: number, item: any) => suma + Number(item?.[1] || 0), 0);
  }

  get totalVentasSemana(): number {
    return (this.datosAdmin.ventasSemanales || [])
      .reduce((suma: number, item: any) => suma + Number(item?.[1] || 0), 0);
  }

  get mejorDia(): string {
    const dias = this.datosAdmin.ventasSemanales || [];
    let mejor = '';
    let maximo = -1;
    for (const dia of dias) {
      const valor = Number(dia?.[1] || 0);
      if (valor > maximo) {
        maximo = valor;
        mejor = String(dia?.[0] || '');
      }
    }
    return maximo > 0 ? mejor.toUpperCase() : '—';
  }

  alturaBarra(valor: any): number {
    const dias = this.datosAdmin.ventasSemanales || [];
    const maximo = dias.reduce((max: number, item: any) => Math.max(max, Number(item?.[1] || 0)), 0);
    if (maximo <= 0) return 0;
    return Math.max(6, Math.round((Number(valor || 0) / maximo) * 100));
  }

  esBarraDelDiaActual(index: number, dia: any): boolean {
    const dias = this.datosAdmin.ventasSemanales || [];
    if (dias.length !== 7) return false;
    const hoy = new Date();
    const formato = new Intl.DateTimeFormat('es-PE', { weekday: 'short' });
    const diaHoy = formato.format(hoy).toUpperCase().replace('.', '');
    const diaItem = String(dia?.[0] || '').toUpperCase().replace('.', '');
    if (diaItem && diaHoy && diaItem === diaHoy) return true;
    const mapeo: Record<number, string[]> = { 1: ['LUN'], 2: ['MAR'], 3: ['MIE'], 4: ['JUE'], 5: ['VIE'], 6: ['SAB'], 0: ['DOM'] };
    const iso = hoy.getDay();
    const posibles = mapeo[iso] || [];
    for (const p of posibles) {
      if (diaItem === p) return true;
    }
    return false;
  }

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
    forkJoin({
      dashboard: this.dashboardService.obtenerDashboard().pipe(catchError(() => of(null))),
      ventas: this.dashboardService.obtenerUltimasVentas().pipe(catchError(() => of([] as any[]))),
      stock: this.dashboardService.obtenerStockValorizado().pipe(catchError(() => of([] as any[]))),
      rotacion: this.dashboardService.obtenerRotacion().pipe(catchError(() => of([] as any[])))
    }).subscribe({
      next: (r: any) => {
        if (r.dashboard) {
          this.datosAdmin = r.dashboard;
        } else {
          this.error = 'No se pudo cargar la información general del panel.';
        }

        this.totalProductosActivos = Number(r.dashboard?.productosActivos ?? 0);

        const stock: any[] = r.stock || [];
        this.sinStock = stock.filter((f: any) => String(f?.[8] || '').toUpperCase().includes('AGOT')).length;
        this.stockCritico = stock.filter((f: any) => String(f?.[8] || '').toUpperCase().includes('CR')).length;

        this.estancados = (r.rotacion || [])
          .filter((f: any) => String(f?.[6] || '').toUpperCase() === 'FANTASMA').length;

        this.ultimasVentas = (r.ventas || []).slice(0, 5).map((v: any) => {
          const detalles: any[] = v?.detalles || [];
          const producto = detalles.length
            ? `${detalles[0]?.nombre_producto} / ${detalles[0]?.talla}` + (detalles.length > 1 ? ` +${detalles.length - 1}` : '')
            : '—';
          return {
            numeroComprobante: `${v?.serie || ''}-${v?.numero || ''}`,
            producto,
            cliente: v?.cliente?.nombre || '—',
            vendedor: v?.vendedor || '—',
            total: Number(v?.total || 0),
            estado: v?.estado || ''
          };
        });

        this.cargando = false;
        this.cd.detectChanges();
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