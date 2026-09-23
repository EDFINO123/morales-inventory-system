import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-vendedores-reporte',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './vendedores-reporte.html',
  styleUrl: './vendedores-reporte.css'
})
export class VendedoresReporte implements OnInit {

  vendedoresLista: any[] = [];
  textoFiltro: string = '';
  filtroSemafaro: 'TODOS' | 'ALTO' | 'PROCESO' | 'BAJO' = 'TODOS';
  
  cargandoDatos: boolean = false;
  cargandoExcel: boolean = false;

  private apiUrl = 'http://localhost:8080/api/reportes';

  constructor(
    private http: HttpClient,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.consultarRendimiento();
  }

  consultarRendimiento(): void {
    this.cargandoDatos = true;
    this.cd.detectChanges();

    this.http.get<any[]>(`${this.apiUrl}/json/rendimiento-vendedores`).subscribe({
      next: (data) => {
        this.vendedoresLista = data;
        this.cargandoDatos = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al consultar rendimiento:', err);
        this.cargandoDatos = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo cargar el reporte de rendimiento.', 'error');
      }
    });
  }

  filtrarSemafaro(estado: 'TODOS' | 'ALTO' | 'PROCESO' | 'BAJO'): void {
    this.filtroSemafaro = estado;
    this.cd.detectChanges();
  }

  // Detecta automáticamente al vendedor con mayor facturación
  get mejorVendedor(): any {
    if (!this.vendedoresLista || this.vendedoresLista.length === 0) return null;
    return [...this.vendedoresLista].sort((a, b) => Number(b[4] || 0) - Number(a[4] || 0))[0];
  }

  // Contadores para el semáforo
  get contarAlto(): number {
    return this.vendedoresLista.filter(item => Number(item[4] || 0) > 1500).length;
  }

  get contarProceso(): number {
    return this.vendedoresLista.filter(item => Number(item[4] || 0) > 0 && Number(item[4] || 0) <= 1500).length;
  }

  get contarBajo(): number {
    return this.vendedoresLista.filter(item => Number(item[4] || 0) === 0).length;
  }

  // Calcula el porcentaje respecto al vendedor que más ha vendido (para la barra de progreso)
  calcularPorcentaje(montoStr: any): number {
    const monto = Number(montoStr || 0);
    const maxMonto = Math.max(...this.vendedoresLista.map(i => Number(i[4] || 0)), 1);
    return (monto / maxMonto) * 100;
  }

  // Helper para usar Number en el HTML
  Number(val: any): number {
    return Number(val || 0);
  }

  get vendedoresFiltrados(): any[] {
    let lista = [...this.vendedoresLista];

    // Filtro por semáforo
    if (this.filtroSemafaro === 'ALTO') {
      lista = lista.filter(item => Number(item[4] || 0) > 1500);
    } else if (this.filtroSemafaro === 'PROCESO') {
      lista = lista.filter(item => Number(item[4] || 0) > 0 && Number(item[4] || 0) <= 1500);
    } else if (this.filtroSemafaro === 'BAJO') {
      lista = lista.filter(item => Number(item[4] || 0) === 0);
    }

    // Filtro por texto en tiempo real
    if (this.textoFiltro && this.textoFiltro.trim() !== '') {
      const termino = this.textoFiltro.toLowerCase().trim();
      lista = lista.filter(item => 
        String(item[1]).toLowerCase().includes(termino) || 
        String(item[2]).toLowerCase().includes(termino)
      );
    }

    return lista;
  }

  get totalVentasMes(): number {
    return this.vendedoresFiltrados.reduce((acc, item) => acc + Number(item[4] || 0), 0);
  }

  get totalComisionesMes(): number {
    return this.vendedoresFiltrados.reduce((acc, item) => acc + Number(item[5] || 0), 0);
  }

  descargarExcel(): void {
    this.cargandoExcel = true;
    this.cd.detectChanges();

    this.http.get(`${this.apiUrl}/excel/rendimiento-vendedores`, { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Reporte_Rendimiento_Vendedores.xlsx`;
        link.click();
        window.URL.revokeObjectURL(url);

        this.cargandoExcel = false;
        this.cd.detectChanges();

        Swal.fire({
          icon: 'success',
          title: '¡Reporte descargado!',
          text: 'El archivo Excel de planillas se generó correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (err) => {
        console.error('Error al generar Excel:', err);
        this.cargandoExcel = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo generar el Excel de rendimiento.', 'error');
      }
    });
  }
}