import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-clientes-frecuentes-reporte',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clientes-frecuentes-reporte.html',
  styleUrl: './clientes-frecuentes-reporte.css'
})
export class ClientesFrecuentesReporte implements OnInit {

  clientesLista: any[] = [];
  textoFiltro: string = '';
  filtroTipo: 'TODOS' | 'VIP' | 'JURIDICO' = 'TODOS';
  cargandoDatos: boolean = false;
  cargandoExcel: boolean = false;

  private apiUrl = 'http://localhost:8080/api/reportes';

  constructor(
    private http: HttpClient,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.consultarClientesFrecuentes();
  }

  consultarClientesFrecuentes(): void {
    this.cargandoDatos = true;
    this.cd.detectChanges();

    this.http.get<any[]>(`${this.apiUrl}/json/clientes-frecuentes`).subscribe({
      next: (data) => {
        this.clientesLista = data;
        this.cargandoDatos = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al consultar clientes frecuentes:', err);
        this.cargandoDatos = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo cargar el reporte de clientes frecuentes.', 'error');
      }
    });
  }

  // Formato de fecha limpio y amigable (DD/MM/YYYY)
  formatearFecha(fechaStr: string): string {
    if (!fechaStr) return 'S/ Registro';
    try {
      const fecha = new Date(fechaStr);
      if (isNaN(fecha.getTime())) return fechaStr;
      return fecha.toLocaleDateString('es-PE', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric'
      });
    } catch (e) {
      return fechaStr;
    }
  }

  // Método auxiliar seguro para la plantilla HTML
  toNum(val: any): number {
    return Number(val || 0);
  }

  filtrarTipo(tipo: 'TODOS' | 'VIP' | 'JURIDICO'): void {
    this.filtroTipo = tipo;
    this.cd.detectChanges();
  }

  get mejorCliente(): any {
    if (!this.clientesLista || this.clientesLista.length === 0) return null;
    return [...this.clientesLista].sort((a, b) => Number(b[4] || 0) - Number(a[4] || 0))[0];
  }

  get clientesFiltrados(): any[] {
    let lista = [...this.clientesLista];

    if (this.filtroTipo === 'VIP') {
      lista = lista.filter(item => Number(item[3] || 0) >= 3);
    } else if (this.filtroTipo === 'JURIDICO') {
      lista = lista.filter(item => String(item[2]).length === 11);
    }

    if (this.textoFiltro && this.textoFiltro.trim() !== '') {
      const termino = this.textoFiltro.toLowerCase().trim();
      lista = lista.filter(item => 
        String(item[1]).toLowerCase().includes(termino) || 
        String(item[2]).toLowerCase().includes(termino)
      );
    }

    return lista;
  }

  descargarExcel(): void {
    this.cargandoExcel = true;
    this.cd.detectChanges();

    this.http.get(`${this.apiUrl}/excel/clientes-frecuentes`, { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Reporte_Clientes_Frecuentes.xlsx`;
        link.click();
        window.URL.revokeObjectURL(url);

        this.cargandoExcel = false;
        this.cd.detectChanges();

        Swal.fire({
          icon: 'success',
          title: '¡Reporte descargado!',
          text: 'El archivo Excel de clientes se generó correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (err) => {
        console.error('Error al generar Excel:', err);
        this.cargandoExcel = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo generar el Excel de clientes.', 'error');
      }
    });
  }
}