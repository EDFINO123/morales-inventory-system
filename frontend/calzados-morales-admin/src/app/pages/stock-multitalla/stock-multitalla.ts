import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductoService } from '../../core/services/producto';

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

  constructor(private productoService: ProductoService, private cd: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.consultarStock();
  }

  consultarStock(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.productoService.listar().subscribe({
      next: (productos) => {
        this.listaStock = (productos || []).map(p => {
          const tallasMap: { [talla: string]: number } = {};

          (p.tallas || []).forEach(pt => {
            const nombre = pt.talla?.nombre;
            if (nombre !== undefined && nombre !== null) {
              tallasMap[String(nombre)] = Number(pt.stock || 0);
            }
          });

          const imagen = (p.imagenes && p.imagenes.length > 0) ? p.imagenes[0]?.imagenUrl : '';

          return {
            id: p.id_producto,
            nombre: p.nombre,
            categoria: p.categoria?.nombre || '—',
            color: p.color?.nombre || '—',
            estado: p.estado,
            imagen: imagen || '',
            tallas: tallasMap
          };
        });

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
    const set = new Set<string>();
    this.listaStock.forEach(s => {
      Object.keys(s.tallas || {}).forEach(t => set.add(t));
    });

    return Array.from(set).sort((a, b) => {
      const na = parseFloat(a);
      const nb = parseFloat(b);
      if (!isNaN(na) && !isNaN(nb)) {
        return na - nb;
      }
      return a.localeCompare(b);
    });
  }

  // 2. Controla las columnas que se pintan en la tabla (se reduce solo si hay filtro activo)
  get tallasAMostrar(): string[] {
    if (this.tallaSeleccionadaFiltro) {
      return [this.tallaSeleccionadaFiltro];
    }
    return this.todasLasTallas;
  }

  getStockTalla(fila: any, tallaNombre: string): any {
    if (Object.prototype.hasOwnProperty.call(fila.tallas || {}, tallaNombre)) {
      return Number(fila.tallas[tallaNombre]);
    }
    return null;
  }

  get stockFiltrado(): any[] {
    const termino = this.busqueda.toLowerCase().trim();

    return this.listaStock.filter(s => {
      const cumpleTexto = !termino ||
        String(s.nombre || '').toLowerCase().includes(termino) ||
        String(s.categoria || '').toLowerCase().includes(termino) ||
        String(s.color || '').toLowerCase().includes(termino);

      let cumpleTalla = true;
      if (this.tallaSeleccionadaFiltro) {
        cumpleTalla = this.getStockTalla(s, this.tallaSeleccionadaFiltro) !== null;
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
      id: s.id,
      nombre: s.nombre,
      categoria: s.categoria,
      color: s.color
    };
    this.imagenProductoModal = s.imagen || '';
    this.cargandoImagen = false;
    this.cd.detectChanges();
  }

  cerrarModal(): void {
    this.productoSeleccionado = null;
  }
}
