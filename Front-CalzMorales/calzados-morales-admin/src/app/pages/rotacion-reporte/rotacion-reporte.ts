import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-rotacion-reporte',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rotacion-reporte.html',
  styleUrl: './rotacion-reporte.css'
})
export class RotacionReporte implements OnInit {

  productosLista: any[] = [];
  textoFiltro: string = '';
  filtroRotacion: 'TODOS' | 'ESTRELLA' | 'REGULAR' | 'FANTASMA' = 'TODOS';
  categoriaSeleccionada: string = 'TODAS';
  
  cargandoDatos: boolean = false;
  cargandoExcel: boolean = false;

  // Variables para el Modal de Liquidación Creativo
  modalLiquidarAbierto: boolean = false;
  productoSeleccionado: any = null;
  nuevoPrecioLiquidar: number | null = null;

  private apiUrl = 'http://localhost:8080/api/reportes';
  private apiProductosUrl = 'http://localhost:8080/api/productos';

  constructor(
    private http: HttpClient,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.consultarRotacion();
  }

  consultarRotacion(): void {
    this.cargandoDatos = true;
    this.cd.detectChanges();

    this.http.get<any[]>(`${this.apiUrl}/json/rotacion-productos`).subscribe({
      next: (data) => {
        this.productosLista = data;
        this.cargandoDatos = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al consultar rotación de productos:', err);
        this.cargandoDatos = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo cargar el reporte de rotación.', 'error');
      }
    });
  }

  filtrarRotacion(estado: 'TODOS' | 'ESTRELLA' | 'REGULAR' | 'FANTASMA'): void {
    this.filtroRotacion = estado;
    this.cd.detectChanges();
  }

  get listaCategorias(): string[] {
    const cats = this.productosLista.map(item => String(item[2] || 'General'));
    return Array.from(new Set(cats));
  }

  get fantasmasLista(): any[] {
    return this.productosLista.filter(item => item[6] === 'FANTASMA');
  }

  get contarEstrellas(): number {
    return this.productosLista.filter(item => item[6] === 'ESTRELLA').length;
  }

  get contarRegulares(): number {
    return this.productosLista.filter(item => item[6] === 'REGULAR').length;
  }

  get contarFantasmas(): number {
    return this.fantasmasLista.length;
  }

  get totalParesEstrellas(): number {
    return this.productosLista
      .filter(item => item[6] === 'ESTRELLA')
      .reduce((acc, item) => acc + Number(item[5] || 0), 0);
  }

  get capitalCongeladoFantasmas(): number {
    return this.fantasmasLista
      .reduce((acc, item) => acc + Number(item[4] || 0), 0);
  }

  toNum(val: any): number {
    return Number(val || 0);
  }

  abrirPanelLiquidacion(): void {
    if (this.fantasmasLista.length === 0) {
      Swal.fire('¡Excelente noticia!', 'No hay productos fantasmas en el almacén en este momento.', 'success');
      return;
    }

    this.productoSeleccionado = null;
    this.nuevoPrecioLiquidar = null;
    this.modalLiquidarAbierto = true;
    this.cd.detectChanges();
  }

  seleccionarProductoFantasma(f: any): void {
    this.productoSeleccionado = f;
    this.nuevoPrecioLiquidar = null;
    this.cd.detectChanges();
  }

  cerrarModalLiquidar(): void {
    this.modalLiquidarAbierto = false;
    this.productoSeleccionado = null;
    this.nuevoPrecioLiquidar = null;
    this.cd.detectChanges();
  }

 guardarNuevoPrecio(): void {
    if (!this.productoSeleccionado) {
      Swal.fire('Atención', 'Por favor selecciona un calzado fantasma de la lista.', 'warning');
      return;
    }

    if (!this.nuevoPrecioLiquidar || this.nuevoPrecioLiquidar <= 0) {
      Swal.fire('Atención', 'Ingresa un precio de oferta válido mayor a 0.', 'warning');
      return;
    }

    const idProducto = this.productoSeleccionado[0];
    const nombreProducto = this.productoSeleccionado[1];
    const nuevoPrecio = this.nuevoPrecioLiquidar;

    // 1. Primero consultamos el producto completo para no perder la categoría, color, material, etc.
    this.http.get<any>(`${this.apiProductosUrl}/${idProducto}`).subscribe({
      next: (productoCompleto) => {
        // 2. Modificamos únicamente el precio
        productoCompleto.precio = nuevoPrecio;

        // 3. Enviamos el objeto completo de vuelta al backend
        this.http.put(`${this.apiProductosUrl}/${idProducto}`, productoCompleto).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: '¡Precio Actualizado!',
              text: `El calzado "${nombreProducto}" ahora cuesta S/ ${nuevoPrecio} y entró en liquidación.`,
              timer: 2000,
              showConfirmButton: false
            });
            this.cerrarModalLiquidar();
            this.consultarRotacion(); // Refresca la tabla y montos
          },
          error: (errUpdate) => {
            console.error('Error al guardar el producto actualizado:', errUpdate);
            Swal.fire('Error', 'No se pudo guardar el nuevo precio en la base de datos.', 'error');
          }
        });
      },
      error: (errGet) => {
        console.error('Error al obtener los detalles del producto:', errGet);
        Swal.fire('Error', 'No se pudo recuperar la información del producto.', 'error');
      }
    });
  }

  get productosFiltrados(): any[] {
    let lista = [...this.productosLista];

    if (this.filtroRotacion === 'ESTRELLA') {
      lista = lista.filter(item => item[6] === 'ESTRELLA');
    } else if (this.filtroRotacion === 'REGULAR') {
      lista = lista.filter(item => item[6] === 'REGULAR');
    } else if (this.filtroRotacion === 'FANTASMA') {
      lista = lista.filter(item => item[6] === 'FANTASMA');
    }

    if (this.categoriaSeleccionada && this.categoriaSeleccionada !== 'TODAS') {
      lista = lista.filter(item => String(item[2]) === this.categoriaSeleccionada);
    }

    if (this.textoFiltro && this.textoFiltro.trim() !== '') {
      const termino = this.textoFiltro.toLowerCase().trim();
      lista = lista.filter(item => 
        String(item[1]).toLowerCase().includes(termino) || 
        String(item[2]).toLowerCase().includes(termino) || 
        String(item[3]).toLowerCase().includes(termino)
      );
    }

    return lista;
  }

  descargarExcel(): void {
    this.cargandoExcel = true;
    this.cd.detectChanges();

    this.http.get(`${this.apiUrl}/excel/rotacion-productos`, { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `Reporte_Rotacion_Productos.xlsx`;
        link.click();
        window.URL.revokeObjectURL(url);

        this.cargandoExcel = false;
        this.cd.detectChanges();

        Swal.fire({
          icon: 'success',
          title: '¡Reporte descargado!',
          text: 'El archivo Excel de rotación se generó correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (err) => {
        console.error('Error al generar Excel:', err);
        this.cargandoExcel = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudo generar el Excel de rotación.', 'error');
      }
    });
  }
}