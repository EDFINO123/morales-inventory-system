import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-stock-multitalla',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './stock-multitalla.html',
  styleUrl: './stock-multitalla.css'
})
export class StockMultiTalla implements OnInit {
  listaStock: any[] = [];
  cargando: boolean = false;
  busqueda: string = '';
  tallaSeleccionadaFiltro: string = '';

  productoSeleccionado: any = null;
  imagenProductoModal: string = '';
  cargandoImagen: boolean = false;

  constructor(private http: HttpClient, private cd: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.consultarStock();
  }

  consultarStock(): void {
    this.cargando = true;
    this.http.get<any[]>('http://localhost:8080/api/reportes/json/stock-multitalla').subscribe({
      next: (datos) => {
        this.listaStock = datos || [];
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar stock dinámico:', err);
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  // 1. Mantiene SIEMPRE la lista completa de tallas para el <select> superior
  get todasLasTallas(): string[] {
    if (this.listaStock.length > 0) {
      const ultimaPos = this.listaStock[0].length - 1;
      return this.listaStock[0][ultimaPos] || [];
    }
    return [];
  }

  // 2. Controla las columnas que se pintan en la tabla (se reduce solo si hay filtro activo)
  get tallasAMostrar(): string[] {
    if (this.tallaSeleccionadaFiltro) {
      return [this.tallaSeleccionadaFiltro];
    }
    return this.todasLasTallas;
  }
  
getStockTalla(fila: any, tallaNombre: string): any {
    const originalTallas = fila[fila.length - 1];
    const realIndex = originalTallas.indexOf(tallaNombre);
    
    if (realIndex !== -1) {
      const valorStock = fila[4 + realIndex];
      // Si el valor es null, undefined o una cadena vacía, retornamos null para que pinte el guion '-'
      if (valorStock === null || valorStock === undefined || valorStock === '') {
        return null;
      }
      return Number(valorStock);
    }
    return null;
  }

  get stockFiltrado(): any[] {
    const termino = this.busqueda.toLowerCase().trim();
    
    return this.listaStock.filter(s => {
      const cumpleTexto = !termino || 
        String(s[1] || '').toLowerCase().includes(termino) || 
        String(s[2] || '').toLowerCase().includes(termino) || 
        String(s[3] || '').toLowerCase().includes(termino);

      let cumpleTalla = true;
      if (this.tallaSeleccionadaFiltro) {
        const stockTallaFiltro = this.getStockTalla(s, this.tallaSeleccionadaFiltro);
        cumpleTalla = stockTallaFiltro !== null;
      }

      return cumpleTexto && cumpleTalla;
    });
  }

  get stockConDisponibilidad(): number {
    return this.stockFiltrado.filter(s => {
      const tallas = this.todasLasTallas;
      for (let i = 0; i < tallas.length; i++) {
        const val = Number(this.getStockTalla(s, tallas[i]) || 0);
        if (val > 0) return true;
      }
      return false;
    }).length;
  }

  get totalTallasAgotadas(): number {
    let contador = 0;
    this.stockFiltrado.forEach(s => {
      const tallas = this.todasLasTallas;
      tallas.forEach(t => {
        const val = this.getStockTalla(s, t);
        if (val !== null && Number(val) === 0) {
          contador++;
        }
      });
    });
    return contador;
  }

  abrirModalDetalle(s: any): void {
    this.productoSeleccionado = {
      id: s[0],
      nombre: s[1],
      categoria: s[2],
      color: s[3]
    };
    this.imagenProductoModal = '';
    this.cargandoImagen = true;
    this.cd.detectChanges();

    this.http.get<any[]>(`http://localhost:8080/api/reportes/productos/imagenes/${s[0]}`).subscribe({
      next: (imgs) => {
        if (imgs && imgs.length > 0) {
          this.imagenProductoModal = typeof imgs[0] === 'string' ? imgs[0] : (imgs[0].imagen_url || '');
        }
        this.cargandoImagen = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar la imagen del producto:', err);
        this.cargandoImagen = false;
        this.cd.detectChanges();
      }
    });
  }

  cerrarModal(): void {
    this.productoSeleccionado = null;
  }

  descargarExcel(): void {
    const filtro = this.busqueda || '';
    const url = `http://localhost:8080/api/reportes/excel/stock-multitalla?filtro=${encodeURIComponent(filtro)}`;
    window.open(url, '_blank');
  }
}