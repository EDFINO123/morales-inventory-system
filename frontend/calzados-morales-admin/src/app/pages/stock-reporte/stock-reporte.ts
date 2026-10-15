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
  ordenAscendente: boolean = true;
  pestanaActiva: 'CRITICO' | 'VALORIZADO' = 'CRITICO';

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

  cambiarPestana(pestana: 'CRITICO' | 'VALORIZADO'): void {
    this.pestanaActiva = pestana;
    this.cd.detectChanges();
  }

  alternarOrdenStock(): void {
    this.ordenAscendente = !this.ordenAscendente;
    this.cd.detectChanges();
  }

  get contarAgotados(): number {
    return this.stockLista.filter(item => item[8] === 'AGOTADO').length;
  }

  get contarCriticos(): number {
    return this.stockLista.filter(item => item[8] === 'CRÍTICO').length;
  }

  get contarDisponibles(): number {
    return this.stockLista.filter(item => item[8] === 'DISPONIBLE').length;
  }

  private aplicarFiltroYOrden(lista: any[]): any[] {
    let resultado = [...lista];

    if (this.textoFiltro && this.textoFiltro.trim() !== '') {
      const termino = this.textoFiltro.toLowerCase().trim();
      resultado = resultado.filter(item =>
        String(item[1]).toLowerCase().includes(termino) ||
        String(item[2]).toLowerCase().includes(termino) ||
        String(item[3]).toLowerCase().includes(termino) ||
        String(item[4]).toLowerCase().includes(termino)
      );
    }

    resultado.sort((a, b) => {
      const stockA = Number(a[5] || 0);
      const stockB = Number(b[5] || 0);
      return this.ordenAscendente ? stockA - stockB : stockB - stockA;
    });

    return resultado;
  }

  get stockCriticoLista(): any[] {
    const criticos = this.stockLista.filter(
      item => item[8] === 'AGOTADO' || item[8] === 'CRÍTICO'
    );
    return this.aplicarFiltroYOrden(criticos);
  }

  get stockValorizadoLista(): any[] {
    return this.aplicarFiltroYOrden(this.stockLista);
  }

  get totalValorizado(): number {
    return this.stockValorizadoLista
      .reduce((acc, item) => acc + Number(item[7] || 0), 0);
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
