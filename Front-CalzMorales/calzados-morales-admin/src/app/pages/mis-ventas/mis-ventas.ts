import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth';
import { VentaService } from '../../core/services/venta';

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
  
  fechaInicio: string = '';
  fechaFin: string = '';
  busqueda: string = '';
  filtroTipoComprobante: string = '';

  constructor(
    private authService: AuthService, 
    private ventaService: VentaService, 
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
    const formatoFecha = (d: Date) => d.toISOString().split('T')[0];

    if (tipo === 'hoy') {
      this.fechaInicio = formatoFecha(hoy);
      this.fechaFin = formatoFecha(hoy);
    } else if (tipo === 'semana') {
      const primerDia = new Date(hoy.setDate(hoy.getDate() - hoy.getDay() + 1));
      const ultimoDia = new Date(hoy.setDate(hoy.getDate() - hoy.getDay() + 7));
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

  get ventasFiltradas(): any[] {
    return this.listaVentas.filter(v => {
      // v[1] = fechaFormateada
      const rawFecha = String(v[1] || '');
      let fechaVentaStr = '';

      if (rawFecha.includes('/')) {
        const partes = rawFecha.split(' ')[0].split('/');
        if (partes.length === 3) {
          fechaVentaStr = `${partes[2]}-${partes[1]}-${partes[0]}`;
        }
      } else {
        fechaVentaStr = rawFecha.substring(0, 10);
      }

      const cumpleFecha = (!this.fechaInicio || (fechaVentaStr && fechaVentaStr >= this.fechaInicio)) &&
                          (!this.fechaFin || (fechaVentaStr && fechaVentaStr <= this.fechaFin));

      // v[3] = comprobante en el nuevo SP
      const comprobanteTexto = String(v[3] || '').toLowerCase();
      const cumpleTipo = !this.filtroTipoComprobante || comprobanteTexto.includes(this.filtroTipoComprobante.toLowerCase());

      // v[4] = clienteNombre, v[3] = comprobante
      const termino = this.busqueda.toLowerCase().trim();
      const cumpleBusqueda = !termino || 
                             String(v[4] || '').toLowerCase().includes(termino) || 
                             String(v[3] || '').toLowerCase().includes(termino);

      return cumpleFecha && cumpleTipo && cumpleBusqueda;
    });
  }

  get totalRecaudado(): number {
    // v[5] = total de la venta en el nuevo SP
    return this.ventasFiltradas.reduce((sum, v) => sum + Number(v[5] || 0), 0);
  }

  get comisionEstimada(): number {
    return this.totalRecaudado * 0.05;
  }

  descargarExcel(): void {
    const inicio = this.fechaInicio || '';
    const fin = this.fechaFin || '';
    const tipo = this.filtroTipoComprobante || '';
    const buscar = this.busqueda || '';

    const url = `http://localhost:8080/api/reportes/excel/mis-ventas/${this.idUsuarioSesion}?inicio=${inicio}&fin=${fin}&tipo=${tipo}&buscar=${buscar}`;
    window.open(url, '_blank');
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