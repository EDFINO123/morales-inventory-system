import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { AuthService } from '../../core/services/auth';
import { VentaService } from '../../core/services/venta';

@Component({
  selector: 'app-mi-historial-comprobantes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mi-historial-comprobantes.html',
  styleUrl: './mi-historial-comprobantes.css'
})
export class MiHistorialComprobantes implements OnInit {
  listaComprobantes: any[] = [];
  comprobantesFiltrados: any[] = [];
  filtroBusqueda: string = '';
  filtroEstado: string = 'TODOS';
  cargando: boolean = false;
  idVendedor: number = 0;

  // Variables para el Modal de Detalle de Ticket
  ventaSeleccionada: any = null;
  detalleProductos: any[] = [];
  mostrarModalDetalle: boolean = false;

  constructor(
    private authService: AuthService,
    private ventaService: VentaService,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const sesion = this.authService.obtenerSesion();
    this.idVendedor = sesion?.id_usuario || 0;

    if (this.idVendedor > 0) {
      this.consultarHistorial();
    } else {
      console.warn('No se encontró un ID de vendedor activo en la sesión.');
      this.cd.detectChanges();
    }
  }

  consultarHistorial(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.ventaService.listarMisVentas(this.idVendedor).subscribe({
      next: (data: any[]) => {
        this.listaComprobantes = (data || []).map(v => {
          const estadoStr = v.estado ? v.estado.toString().toUpperCase().trim() : 'REGISTRADA';
          const esActivo = estadoStr === 'REGISTRADA' || estadoStr === 'ACTIVO' || estadoStr === '1';

          return {
            idVenta: v.id_venta,
            tipoComprobante: v.tipo_comprobante || 'Ticket',
            serieCorrelativo: `${v.serie || ''}-${v.numero || ''}`,
            fecha: v.fecha ? v.fecha.toString().split('T')[0] : '',
            total: v.total || 0,
            metodoPago: v.metodo_pago || 'Efectivo',
            esActivo: esActivo,
            estadoTexto: esActivo ? 'Registrada' : 'Anulado',
            cliente: v.cliente?.nombre || 'Cliente General',
            detalles: v.detalles || []
          };
        });
        this.aplicarFiltros();
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar historial de comprobantes:', err);
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  aplicarFiltros(): void {
    const texto = (this.filtroBusqueda || '').toLowerCase().trim();

    this.comprobantesFiltrados = this.listaComprobantes.filter(v => {
      let cumpleEstado = true;
      if (this.filtroEstado === 'ACTIVO') cumpleEstado = v.esActivo === true;
      if (this.filtroEstado === 'ANULADO') cumpleEstado = v.esActivo === false;

      const cumpleTexto = !texto ||
        v.serieCorrelativo.toLowerCase().includes(texto) ||
        v.cliente.toLowerCase().includes(texto) ||
        v.metodoPago.toLowerCase().includes(texto) ||
        v.tipoComprobante.toLowerCase().includes(texto);

      return cumpleEstado && cumpleTexto;
    });
  }

  cambiarFiltroEstado(estado: string): void {
    this.filtroEstado = estado;
    this.aplicarFiltros();
  }

  verDetalleVenta(venta: any): void {
    this.ventaSeleccionada = venta;
    this.mostrarModalDetalle = true;
    this.detalleProductos = (venta.detalles || []).map((d: any) => ({
      producto: d.nombre_producto || 'Producto',
      talla: d.talla || 'Única',
      color: '—',
      cantidad: d.cantidad || 0,
      precioUnitario: d.precio || 0,
      subtotal: d.subtotal || 0
    }));
    this.cd.detectChanges();
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle = false;
    this.ventaSeleccionada = null;
    this.detalleProductos = [];
  }

  anularComprobante(): void {
    if (!this.ventaSeleccionada || !this.ventaSeleccionada.esActivo) {
      return;
    }
    const venta = this.ventaSeleccionada;

    Swal.fire({
      title: '¿Anular este comprobante?',
      html: `El comprobante <b>${venta.serieCorrelativo}</b> pasará a estado <b>ANULADO</b>.<br>Se repondrá el stock de los productos de esta venta.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, anular',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#ff4d3d',
      cancelButtonColor: '#6c757d',
      reverseButtons: true
    }).then((result) => {
      if (!result.isConfirmed) {
        return;
      }

      this.ventaService.anular(venta.idVenta).subscribe({
        next: () => {
          this.cerrarModalDetalle();
          this.consultarHistorial();
          Swal.fire({
            icon: 'success',
            title: 'Comprobante anulado',
            text: 'El stock fue repuesto correctamente.',
            timer: 1800,
            showConfirmButton: false
          });
        },
        error: (err) => {
          const mensaje = err?.error?.error || 'No se pudo anular el comprobante.';
          Swal.fire({ icon: 'error', title: 'Error', text: mensaje });
        }
      });
    });
  }

  // Descarga del PDF oficial generado por el Backend (Java)
  generarTicketPDF(): void {
    if (!this.ventaSeleccionada) return;

    this.ventaService.descargarComprobantePdf(this.ventaSeleccionada.idVenta).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Comprobante_${this.ventaSeleccionada.idVenta}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error('Error al descargar el comprobante en PDF:', err);
      }
    });
  }
}
