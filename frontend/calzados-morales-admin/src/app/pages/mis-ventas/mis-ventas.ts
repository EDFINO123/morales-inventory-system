import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth';
import { VentaService } from '../../core/services/venta';
import { ReporteService } from '../../core/services/reporte';

@Component({
  selector: 'app-mis-ventas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mis-ventas.html',
  styleUrl: './mis-ventas.css'
})
export class MisVentas implements OnInit {
  idUsuarioSesion: number = 0;
  listaVentas: any[] = [];
  cargando: boolean = false;
  descargandoExcel: boolean = false;

  fechaInicio: string = '';
  fechaFin: string = '';
  busqueda: string = '';
  filtroTipoComprobante: string = '';

  constructor(
    private authService: AuthService,
    private ventaService: VentaService,
    private reporteService: ReporteService,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const sesion = this.authService.obtenerSesion();
    this.idUsuarioSesion = sesion?.id_usuario || 0;

    if (this.idUsuarioSesion > 0) {
      this.seleccionarPeriodo('hoy');
    } else {
      console.warn('No se encontró un ID de usuario activo en la sesión.');
      this.cargando = false;
      this.cd.detectChanges();
    }
  }

  seleccionarPeriodo(tipo: 'hoy' | 'semana' | 'mes'): void {
    const hoy = new Date();
    const formatoFecha = (d: Date) => {
      const y = d.getFullYear();
      const m = String(d.getMonth() + 1).padStart(2, '0');
      const dia = String(d.getDate()).padStart(2, '0');
      return `${y}-${m}-${dia}`;
    };

    if (tipo === 'hoy') {
      this.fechaInicio = formatoFecha(hoy);
      this.fechaFin = formatoFecha(hoy);
    } else if (tipo === 'semana') {
      const diaSemana = (hoy.getDay() + 6) % 7; // lunes = 0
      const primerDia = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate() - diaSemana);
      const ultimoDia = new Date(primerDia.getFullYear(), primerDia.getMonth(), primerDia.getDate() + 6);
      this.fechaInicio = formatoFecha(primerDia);
      this.fechaFin = formatoFecha(ultimoDia);
    } else if (tipo === 'mes') {
      const primerDiaMes = new Date(hoy.getFullYear(), hoy.getMonth(), 1);
      const ultimoDiaMes = new Date(hoy.getFullYear(), hoy.getMonth() + 1, 0);
      this.fechaInicio = formatoFecha(primerDiaMes);
      this.fechaFin = formatoFecha(ultimoDiaMes);
    }

    this.consultarVentas();
  }

  consultarVentas(): void {
    if (!this.idUsuarioSesion) return;

    this.cargando = true;
    this.cd.detectChanges();

    this.ventaService.listarMisVentas(this.idUsuarioSesion).subscribe({
      next: (datos: any[]) => {
        this.listaVentas = datos || [];
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (err: any) => {
        console.error('Error al consultar ventas:', err);
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  private soloFecha(fecha: any): string {
    return String(fecha || '').split('T')[0];
  }

  fechaMostrar(fecha: any): string {
    const iso = String(fecha || '');
    if (!iso) return '';
    const [fechaParte, horaParte] = iso.split('T');
    const [y, m, d] = fechaParte.split('-');
    const hora = (horaParte || '').substring(0, 5);
    const base = `${d}/${m}/${y}`;
    return hora ? `${base} ${hora}` : base;
  }

  comprobante(v: any): string {
    return `${v?.serie || ''}-${v?.numero || ''}`;
  }

  get ventasFiltradas(): any[] {
    const termino = this.busqueda.toLowerCase().trim();

    return this.listaVentas.filter(v => {
      const fechaVentaStr = this.soloFecha(v?.fecha);

      const cumpleFecha = (!this.fechaInicio || (fechaVentaStr && fechaVentaStr >= this.fechaInicio)) &&
                          (!this.fechaFin || (fechaVentaStr && fechaVentaStr <= this.fechaFin));

      const tipoTexto = String(v?.tipo_comprobante || '').toLowerCase();
      const cumpleTipo = !this.filtroTipoComprobante || tipoTexto.includes(this.filtroTipoComprobante.toLowerCase());

      const clienteNombre = String(v?.cliente?.nombre || '').toLowerCase();
      const cumpleBusqueda = !termino ||
                             clienteNombre.includes(termino) ||
                             this.comprobante(v).toLowerCase().includes(termino);

      return cumpleFecha && cumpleTipo && cumpleBusqueda;
    });
  }

  get totalRecaudado(): number {
    return this.ventasFiltradas
      .filter(v => this.esActiva(v))
      .reduce((sum, v) => sum + Number(v?.total || 0), 0);
  }

  get comisionEstimada(): number {
    return this.totalRecaudado * 0.05;
  }

  // Una venta anulada no debe sumar en el total recaudado ni en la comision.
  esActiva(v: any): boolean {
    const estado = String(v?.estado ?? 'REGISTRADA').toUpperCase().trim();
    return estado === 'REGISTRADA' || estado === 'ACTIVO' || estado === '1';
  }

  descargarExcel(): void {
    if (!this.idUsuarioSesion) return;

    this.descargandoExcel = true;
    this.cd.detectChanges();

    this.reporteService.exportarMisVentasExcel(
      this.idUsuarioSesion,
      this.fechaInicio,
      this.fechaFin,
      this.filtroTipoComprobante,
      this.busqueda
    ).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `MisVentas_${this.idUsuarioSesion}.xlsx`;
        link.click();
        window.URL.revokeObjectURL(url);
        this.descargandoExcel = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al exportar ventas a Excel:', err);
        this.descargandoExcel = false;
        this.cd.detectChanges();
      }
    });
  }

  descargarPdf(idVenta: number): void {
    this.ventaService.descargarComprobantePdf(idVenta).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Comprobante_${idVenta}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error('Error al descargar el comprobante en PDF:', err);
      }
    });
  }
}
