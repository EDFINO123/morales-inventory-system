import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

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
  idVendedor: number = 1;

  clienteSeleccionado: any = null;
  mostrarModalDetalle: boolean = false;
  copiadoTexto: string = '';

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

    this.consultarMisClientes();
  }

 consultarMisClientes(): void {
    this.cargando = true;
    this.http.get<any[]>(`http://localhost:8080/api/reportes/json/mis-clientes/${this.idVendedor}`).subscribe({
      next: (data) => {
        this.listaClientes = (data || []).map(c => {
          // Validamos de forma segura que c[2] exista antes de hacer operaciones de texto
          let apellidoCrudo = c[2] ? c[2].toString() : '';
          const esJuridica = apellidoCrudo.includes('Persona Jurídica') || (c[3] && c[3].toString().length === 11);
          
          let apellidoLimpio = apellidoCrudo;
          if (esJuridica) {
            apellidoLimpio = apellidoLimpio.replace('Persona Jurídica', '').trim();
          }

          let tipoAvatar = 'HOMBRE'; 
          if (esJuridica) {
            tipoAvatar = 'EMPRESA'; 
          }

          return {
            id_cliente: c[0] || '',
            nombre: c[1] || 'Sin Nombre',
            apellido: apellidoLimpio,
            documento: c[3] || 'S/D',
            telefono: c[4] || 'No registrado',
            correo: c[5] || 'No registrado',
            fecha_registro: c[6] || '',
            tipo: esJuridica ? 'JURIDICA' : 'NATURAL',
            estiloAvatar: tipoAvatar
          };
        });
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

    this.http.get<any>(`http://localhost:8080/api/reportes/json/cliente-resumen/${this.idVendedor}/${cliente.id_cliente}`).subscribe({
      next: (res) => {
        this.clienteSeleccionado.totalCompras = res.totalCompras || 0;
        this.clienteSeleccionado.totalGastado = res.totalGastado || 0;
        
        // Limpiamos la fecha de la última venta para que no se vea fea con la hora en formato largo
        let fechaCruda = res.ultimaCompra;
        if (fechaCruda && fechaCruda !== 'N/A') {
          this.clienteSeleccionado.ultimaCompra = fechaCruda.toString().split('T')[0];
        } else {
          this.clienteSeleccionado.ultimaCompra = 'Sin compras recientes';
        }

        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar resumen comercial del cliente:', err);
      }
    });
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