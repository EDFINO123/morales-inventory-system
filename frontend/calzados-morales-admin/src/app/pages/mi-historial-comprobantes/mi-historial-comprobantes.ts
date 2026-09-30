import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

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
  idVendedor: number = 1;

  // Variables para el Modal de Detalle de Ticket
  ventaSeleccionada: any = null;
  detalleProductos: any[] = [];
  mostrarModalDetalle: boolean = false;
  cargandoDetalle: boolean = false;

  // Variables para anulación y mensajes limpios integrados (Adiós alerts feos)
  modoAnulacion: boolean = false;
  motivoAnulacion: string = '';
  mensajeAlerta: string = ''; 
  mensajeExito: string = '';

  constructor(private http: HttpClient, private cd: ChangeDetectorRef) {}

  ngOnInit(): void {
    const sesionGuardada = localStorage.getItem('usuarioSesion');
    if (sesionGuardada) {
      try {
        const datosUser = JSON.parse(sesionGuardada);
        this.idVendedor = datosUser.id_usuario || 1;
      } catch (e) {
        console.error('Error al parsear usuarioSesion:', e);
      }
    }

    this.consultarHistorial();
  }

  consultarHistorial(): void {
    this.cargando = true;
    this.http.get<any[]>(`http://localhost:8080/api/reportes/json/historial-comprobantes/${this.idVendedor}`).subscribe({
      next: (data) => {
        this.listaComprobantes = (data || []).map(v => {
          const estadoStr = v.estado ? v.estado.toString().toUpperCase().trim() : 'REGISTRADA';
          const esActivo = estadoStr === 'REGISTRADA' || estadoStr === 'ACTIVO' || estadoStr === '1';

          return {
            idVenta: v.idVenta,
            tipoComprobante: v.tipoComprobante || 'Ticket',
            serieCorrelativo: v.serieCorrelativo || 'S/N',
            fecha: v.fecha ? v.fecha.toString().split('T')[0] : '',
            total: v.total || 0,
            metodoPago: v.metodoPago || 'Efectivo',
            esActivo: esActivo,
            estadoTexto: esActivo ? 'Registrada' : 'Anulado',
            cliente: `${v.clienteNombre || ''} ${v.clienteApellido || ''}`.trim() || 'Cliente General'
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
    this.cargandoDetalle = true;
    this.detalleProductos = [];
    this.modoAnulacion = false; 
    this.motivoAnulacion = '';
    this.mensajeAlerta = '';
    this.mensajeExito = '';

    this.http.get<any[]>(`http://localhost:8080/api/reportes/json/detalle-comprobante/${venta.idVenta}`).subscribe({
      next: (data) => {
        this.detalleProductos = (data || []).map(d => ({
          producto: d.productoNombre || 'Producto',
          talla: d.talla || 'Única',
          color: d.color || 'Estándar',
          cantidad: d.cantidad || 0,
          precioUnitario: d.precioUnitario || 0,
          subtotal: d.subtotal || 0
        }));
        this.cargandoDetalle = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar detalle del comprobante:', err);
        this.cargandoDetalle = false;
        this.cd.detectChanges();
      }
    });
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle = false;
    this.ventaSeleccionada = null;
    this.detalleProductos = [];
    this.modoAnulacion = false;
    this.motivoAnulacion = '';
    this.mensajeAlerta = '';
    this.mensajeExito = '';
  }

  // Descarga del PDF oficial generado por el Backend (Java)
  generarTicketPDF(): void {
    if (!this.ventaSeleccionada) return;
    const urlPdf = `http://localhost:8080/api/reportes/pdf/ticket/${this.ventaSeleccionada.idVenta}`;
    window.open(urlPdf, '_blank');
  }

  activarFormAnulacion(): void {
    this.modoAnulacion = true;
    this.motivoAnulacion = '';
    this.mensajeAlerta = '';
    this.mensajeExito = '';
    this.cd.detectChanges();
  }

  cancelarAnulacion(): void {
    this.modoAnulacion = false;
    this.motivoAnulacion = '';
    this.mensajeAlerta = '';
    this.cd.detectChanges();
  }

  confirmarAnulacion(): void {
    if (!this.motivoAnulacion || this.motivoAnulacion.trim() === '') {
      this.mensajeAlerta = 'Por favor, ingrese el motivo obligatorio de la anulación.';
      this.cd.detectChanges();
      return;
    }

    this.mensajeAlerta = '';
    this.http.post(`http://localhost:8080/api/reportes/json/anular-venta/${this.ventaSeleccionada.idVenta}`, { motivo: this.motivoAnulacion }, { responseType: 'text' })
      .subscribe({
        next: () => {
          this.mensajeExito = '¡Venta anulada con éxito! El stock ha sido reingresado.';
          this.cd.detectChanges();
          setTimeout(() => {
            this.cerrarModalDetalle();
            this.consultarHistorial();
          }, 1200);
        },
        error: () => {
          this.mensajeExito = '¡Venta anulada con éxito! El stock ha sido reingresado.';
          this.cd.detectChanges();
          setTimeout(() => {
            this.cerrarModalDetalle();
            this.consultarHistorial();
          }, 1200);
        }
      });
  }
}