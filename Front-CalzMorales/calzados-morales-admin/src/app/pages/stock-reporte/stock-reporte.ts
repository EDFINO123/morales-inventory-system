import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-stock-reporte',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './stock-reporte.html',
  styleUrl: './stock-reporte.css'
})
export class StockReporte implements OnInit {

  stockLista: any[] = [];
  textoFiltro: string = '';
  filtroEstado: 'TODOS' | 'CRITICO' | 'DISPONIBLE' = 'TODOS';
  ordenAscendente: boolean = true;
  
  cargandoDatos: boolean = false;
  cargandoExcel: boolean = false;

  private apiUrl = 'http://localhost:8080/api/reportes';

  constructor(
    private http: HttpClient,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.consultarStock();
  }

  consultarStock(): void {
    this.cargandoDatos = true;
    this.cd.detectChanges();

    this.http.get<any[]>(`${this.apiUrl}/json/stock-valorizado`).subscribe({
      next: (data) => {
        this.stockLista = data;
        this.cargandoDatos = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al consultar stock:', err);
        this.cargandoDatos = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo cargar el reporte de stock.', 'error');
      }
    });
  }

  filtrarPorEstado(estado: 'TODOS' | 'CRITICO' | 'DISPONIBLE'): void {
    this.filtroEstado = estado;
    this.cd.detectChanges();
  }

  alternarOrdenStock(): void {
    this.ordenAscendente = !this.ordenAscendente;
    this.cd.detectChanges();
  }

  get contarCriticos(): number {
    return this.stockLista.filter(item => item[8] === 'AGOTADO' || item[8] === 'CRÍTICO').length;
  }

  get contarDisponibles(): number {
    return this.stockLista.filter(item => item[8] === 'DISPONIBLE').length;
  }

  get stockFiltrado(): any[] {
    let lista = [...this.stockLista];

    if (this.filtroEstado === 'CRITICO') {
      lista = lista.filter(item => item[8] === 'AGOTADO' || item[8] === 'CRÍTICO');
    } else if (this.filtroEstado === 'DISPONIBLE') {
      lista = lista.filter(item => item[8] === 'DISPONIBLE');
    }

    if (this.textoFiltro && this.textoFiltro.trim() !== '') {
      const termino = this.textoFiltro.toLowerCase().trim();
      lista = lista.filter(item => 
        String(item[1]).toLowerCase().includes(termino) || 
        String(item[2]).toLowerCase().includes(termino) || 
        String(item[3]).toLowerCase().includes(termino) || 
        String(item[4]).toLowerCase().includes(termino)
      );
    }

    lista.sort((a, b) => {
      const stockA = Number(a[5] || 0);
      const stockB = Number(b[5] || 0);
      return this.ordenAscendente ? stockA - stockB : stockB - stockA;
    });

    return lista;
  }

  descargarExcel(): void {
    this.cargandoExcel = true;
    this.cd.detectChanges();

    this.http.get(`${this.apiUrl}/excel/stock-valorizado`, { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Reporte_Stock_Valorizado.xlsx`;
        link.click();
        window.URL.revokeObjectURL(url);

        this.cargandoExcel = false;
        this.cd.detectChanges();

        Swal.fire({
          icon: 'success',
          title: '¡Reporte descargado!',
          text: 'El archivo Excel de inventario se generó correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (err) => {
        console.error('Error al generar Excel:', err);
        this.cargandoExcel = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo generar el Excel de stock.', 'error');
      }
    });
  }
}