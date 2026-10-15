import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth';
import { ReporteService } from '../../core/services/reporte';

@Component({
  selector: 'app-mis-clientes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mis-clientes.html',
  styleUrl: './mis-clientes.css'
})
export class MisClientes implements OnInit {
  listaClientes: any[] = [];
  clientesFiltrados: any[] = [];
  filtroBusqueda: string = '';
  filtroTipo: string = 'TODOS';
  cargando: boolean = false;
  idVendedor: number = 0;

  clienteSeleccionado: any = null;
  mostrarModalDetalle: boolean = false;
  copiadoTexto: string = '';

  constructor(
    private authService: AuthService,
    private reporteService: ReporteService,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const sesion = this.authService.obtenerSesion();
    this.idVendedor = sesion?.id_usuario || 0;

    if (this.idVendedor > 0) {
      this.consultarClientes();
    } else {
      console.warn('No se encontró un ID de vendedor activo en la sesión.');
      this.cd.detectChanges();
    }
  }

  consultarClientes(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.reporteService.misClientes(this.idVendedor).subscribe({
      next: (data: any[]) => {
        this.listaClientes = (data || []).map(c => ({
          id_cliente: c.id_cliente || '',
          nombre: c.nombre || 'Sin Nombre',
          apellido: c.apellido || '',
          documento: c.documento || 'S/D',
          telefono: c.telefono || 'No registrado',
          correo: c.correo || 'No registrado',
          fecha_registro: c.fecha_registro || '',
          tipo: (c.tipo || 'NATURAL').toUpperCase() === 'JURIDICA' ? 'JURIDICA' : 'NATURAL',
          estiloAvatar: (c.tipo || 'NATURAL').toUpperCase() === 'JURIDICA' ? 'EMPRESA' : 'HOMBRE',
          totalCompras: c.totalCompras || 0,
          totalGastado: c.totalGastado || 0,
          ultimaCompra: c.ultimaCompra || 'Sin compras recientes'
        }));
        this.aplicarFiltros();
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar clientes captados:', err);
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  aplicarFiltros(): void {
    const texto = (this.filtroBusqueda || '').toLowerCase().trim();

    this.clientesFiltrados = this.listaClientes.filter(c => {
      const cumpleTipo = this.filtroTipo === 'TODOS' || c.tipo === this.filtroTipo;
      const cumpleTexto = !texto ||
        (c.nombre && c.nombre.toLowerCase().includes(texto)) ||
        (c.apellido && c.apellido.toLowerCase().includes(texto)) ||
        (c.documento && c.documento.includes(texto)) ||
        (c.telefono && c.telefono.includes(texto));

      return cumpleTipo && cumpleTexto;
    });
  }

  cambiarFiltroTipo(tipo: string): void {
    this.filtroTipo = tipo;
    this.aplicarFiltros();
  }

  verDetalleCliente(cliente: any): void {
    this.clienteSeleccionado = cliente;
    this.mostrarModalDetalle = true;
    this.copiadoTexto = '';
    this.cd.detectChanges();
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle = false;
    this.clienteSeleccionado = null;
  }

  copiarAlPortapapeles(texto: string): void {
    navigator.clipboard.writeText(texto).then(() => {
      this.copiadoTexto = '¡Copiado!';
      setTimeout(() => {
        this.copiadoTexto = '';
        this.cd.detectChanges();
      }, 2000);
      this.cd.detectChanges();
    });
  }
}
