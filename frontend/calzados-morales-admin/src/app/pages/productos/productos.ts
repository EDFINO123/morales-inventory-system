import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  OnInit,
  ViewChild
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  Producto,
  ProductoTalla
} from '../../core/models/producto';

import { Categoria } from '../../core/models/categoria';
import { Color } from '../../core/models/color';
import { Material } from '../../core/models/material';
import { Talla } from '../../core/models/talla';

import { ProductoService } from '../../core/services/producto';
import { TallaService } from '../../core/services/talla';
import { CategoriaService } from '../../core/services/categoria';
import { ColorService } from '../../core/services/color';
import { MaterialService } from '../../core/services/material';
import { AuthService } from '../../core/services/auth';
import { ReporteService } from '../../core/services/reporte';

import Swal from 'sweetalert2';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './productos.html',
  styleUrl: './productos.css'
})
export class Productos implements OnInit {

  @ViewChild('fileInput') fileInput?: ElementRef<HTMLInputElement>;

  productos: Producto[] = [];
  categorias: Categoria[] = [];
  colores: Color[] = [];
  materiales: Material[] = [];
  tallasDisponibles: Talla[] = [];
  tallasSeleccionadas: ProductoTalla[] = [];

  // CONTROL DE ROL (ADMIN VS VENDEDOR)
  esAdministrador: boolean = true;

  // REGISTRO DE ELIMINACIONES PENDIENTES
  imagenesAEliminar: number[] = [];

  // Buscador y Paginación
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  // ESTADOS Y FILTROS DE EXPORTACIÓN AVANZADA
  cargandoExcel: boolean = false;
  cargandoPdf: boolean = false;
  mostrarModalExportar: boolean = false;
  tipoExportacionPendiente: 'excel' | 'pdf' = 'excel';
  idCategoriaFiltroExport: number | null = null;
  productosSeleccionadosIds: { [key: number]: boolean } = {};

  productoActual: Producto = {
    nombre: '',
    descripcion: '',
    precio: 0,
    estado: true,
    categoria: { nombre: '' },
    color: null,
    material: null,
    imagenes: [],
    tallas: []
  };

  idCategoriaSeleccionada: number | null = null;
  idColorSeleccionado: number | null = null;
  idMaterialSeleccionado: number | null = null;

  archivoSeleccionado: File | null = null;
  vistaPreviaImagen: string | null = null;
  subiendoImagen = false;
  mostrarFormulario = false;
  editando = false;
  cargando = false;

  constructor(
    private productoService: ProductoService,
    private categoriaService: CategoriaService,
    private colorService: ColorService,
    private materialService: MaterialService,
    private tallaService: TallaService,
    private authService: AuthService,
    private reporteService: ReporteService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor' || sesion.rol === 'vendedor')) {
      this.esAdministrador = false;
    }
  }

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargarProductos();
    this.cargarCategorias();
    this.cargarColores();
    this.cargarMateriales();
    this.cargarTallas();
  }

  cargarTallas(): void {
    this.tallaService.listar().subscribe({
      next: (datos) => {
        this.tallasDisponibles = datos.filter(t => t.estado);
        this.cd.detectChanges();
      },
      error: (error) => console.error('Error tallas:', error)
    });
  }

  cargarProductos(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.productoService.listar().subscribe({
      next: (datos) => {
        this.productos = datos;
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error al cargar productos:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar los productos.', 'error');
      }
    });
  }

  cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (datos) => {
        this.categorias = datos.filter(c => c.estado);
        this.cd.detectChanges();
      },
      error: (error) => console.error('Error categorías:', error)
    });
  }

  cargarColores(): void {
    this.colorService.listar().subscribe({
      next: (datos) => {
        this.colores = datos.filter(c => c.estado);
        this.cd.detectChanges();
      },
      error: (error) => console.error('Error colores:', error)
    });
  }

  cargarMateriales(): void {
    this.materialService.listar().subscribe({
      next: (datos) => {
        this.materiales = datos.filter(m => m.estado);
        this.cd.detectChanges();
      },
      error: (error) => console.error('Error materiales:', error)
    });
  }

  // ==========================================
  // GESTIÓN DEL MODAL Y SELECCIÓN DE EXPORTACIÓN
  // ==========================================
  
  get categoriasConProductos(): Categoria[] {
    return this.categorias.filter(cat => 
      this.productos.some(p => p.categoria?.id_categoria === cat.id_categoria)
    );
  }

  abrirModalExportar(tipo: 'excel' | 'pdf'): void {
    this.tipoExportacionPendiente = tipo;
    this.idCategoriaFiltroExport = null;
    
    this.productosSeleccionadosIds = {};
    this.productos.forEach(p => {
      if (p.id_producto) {
        this.productosSeleccionadosIds[p.id_producto] = true;
      }
    });

    this.mostrarModalExportar = true;
    this.cd.detectChanges();
  }

  cerrarModalExportar(): void {
    this.mostrarModalExportar = false;
    this.cargandoExcel = false;
    this.cargandoPdf = false;
    this.cd.detectChanges();
  }

  get productosParaExportarModal(): Producto[] {
    if (!this.idCategoriaFiltroExport) {
      return this.productos;
    }
    return this.productos.filter(p => p.categoria?.id_categoria === this.idCategoriaFiltroExport);
  }

  seleccionarTodosCheckboxesModal(event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.productosParaExportarModal.forEach(p => {
      if (p.id_producto) {
        this.productosSeleccionadosIds[p.id_producto] = checked;
      }
    });
    this.cd.detectChanges();
  }

  // NUEVO: Cuenta únicamente los productos marcados QUE PERTENECEN A LA VISTA ACTUAL DEL MODAL
  get idsSeleccionadosArray(): number[] {
    const idsVisiblesModal = this.productosParaExportarModal.map(p => p.id_producto);
    return Object.keys(this.productosSeleccionadosIds)
      .filter(id => this.productosSeleccionadosIds[Number(id)] && idsVisiblesModal.includes(Number(id)))
      .map(Number);
  }

  ejecutarExportacionModal(): void {
    if (this.idsSeleccionadosArray.length === 0) {
      Swal.fire('Atención', 'Debes mantener al menos un producto seleccionado para exportar el reporte.', 'warning');
      return;
    }

    if (this.tipoExportacionPendiente === 'excel') {
      this.cargandoExcel = true;
    } else {
      this.cargandoPdf = true;
    }
    this.cd.detectChanges();

    const ids = this.idsSeleccionadosArray.join(',');
    const catId = this.idCategoriaFiltroExport ? this.idCategoriaFiltroExport : '';
    const busquedaTxt = this.busqueda ? encodeURIComponent(this.busqueda.trim()) : '';

    this.reporteService.descargarCatalogo(this.tipoExportacionPendiente, ids, String(catId), busquedaTxt).subscribe({
      next: (blob) => {
        const urlObjeto = window.URL.createObjectURL(blob);

        if (this.tipoExportacionPendiente === 'excel') {
          const link = document.createElement('a');
          link.href = urlObjeto;
          link.download = 'Catalogo_Productos.xlsx';
          link.click();
          window.URL.revokeObjectURL(urlObjeto);
        } else {
          window.open(urlObjeto, '_blank');
          setTimeout(() => window.URL.revokeObjectURL(urlObjeto), 5000);
        }

        this.cerrarModalExportar();
      },
      error: (error) => {
        console.error('Error al exportar catálogo:', error);
        this.cerrarModalExportar();
        Swal.fire('Error', 'No se pudo exportar el catálogo. Verifique su sesión.', 'error');
      }
    });
  }

  // ==========================================
  // FILTRADO Y PAGINACIÓN
  // ==========================================
  get productosFiltrados(): Producto[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.productos.filter(p => 
      p.nombre.toLowerCase().includes(termino) ||
      (p.categoria?.nombre && p.categoria.nombre.toLowerCase().includes(termino))
    );
  }

  get productosPaginados(): Producto[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.productosFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.productosFiltrados.length / this.itemsPorPagina) || 1;
  }

  cambiarPagina(nuevaPagina: number): void {
    if (nuevaPagina >= 1 && nuevaPagina <= this.totalPaginas) {
      this.paginaActual = nuevaPagina;
      this.cd.detectChanges();
    }
  }

  limpiarBuscador(): void {
    this.busqueda = '';
    this.paginaActual = 1;
    this.cd.detectChanges();
  }

  // ==========================================
  // MÉTODOS DE STOCK Y FORMATO DE PRECIO
  // ==========================================
  calcularStockTotal(producto: Producto): number {
    if (!producto.tallas || producto.tallas.length === 0) return 0;
    return producto.tallas.reduce((acc, pt) => acc + (pt.stock || 0), 0);
  }

  formatearPrecioBlur(): void {
    if (this.productoActual.precio) {
      this.productoActual.precio = Number(Number(this.productoActual.precio).toFixed(2));
      this.cd.detectChanges();
    }
  }

  // ==========================================
  // LÓGICA DE FORMULARIO
  // ==========================================
  nuevoProducto(): void {
    if (!this.esAdministrador) return;

    this.productoActual = {
      nombre: '',
      descripcion: '',
      precio: 0,
      estado: true,
      categoria: { nombre: '' },
      color: null,
      material: null,
      imagenes: [],
      tallas: []
    };

    this.idCategoriaSeleccionada = null;
    this.idColorSeleccionado = null;
    this.idMaterialSeleccionado = null;
    this.tallasSeleccionadas = [];
    this.imagenesAEliminar = [];
    this.editando = false;
    this.mostrarFormulario = true;
    this.limpiarFotoPendiente();
    this.cd.detectChanges();
  }

  editarProducto(producto: Producto): void {
    if (!this.esAdministrador) return;

    this.productoActual = JSON.parse(JSON.stringify(producto));
    this.idCategoriaSeleccionada = producto.categoria?.id_categoria ?? null;
    this.idColorSeleccionado = producto.color?.id_color ?? null;
    this.idMaterialSeleccionado = producto.material?.id_material ?? null;

    this.tallasSeleccionadas = producto.tallas
      ? producto.tallas.map(pt => ({ ...pt, talla: { ...pt.talla } }))
      : [];

    this.imagenesAEliminar = [];
    this.editando = true;
    this.mostrarFormulario = true;
    this.limpiarFotoPendiente();
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esAdministrador) return;

    const nombreLimpio = this.productoActual.nombre.trim();

    if (!nombreLimpio) {
      Swal.fire('Campo Requerido', 'Ingrese el nombre del producto.', 'warning');
      return;
    }

    const existeNombre = this.productos.some(p => 
      p.nombre.trim().toLowerCase() === nombreLimpio.toLowerCase() &&
      (!this.editando || p.id_producto !== this.productoActual.id_producto)
    );

    if (existeNombre) {
      Swal.fire('Producto Existente', `Ya existe un producto registrado con el nombre "${nombreLimpio}".`, 'warning');
      return;
    }

    const precioNum = Number(this.productoActual.precio);
    if (isNaN(precioNum) || precioNum < 10 || precioNum > 2000) {
      Swal.fire('Precio Inválido', 'El precio debe estar entre S/ 10.00 y S/ 2,000.00.', 'warning');
      return;
    }
    this.productoActual.precio = Number(precioNum.toFixed(2));

    if (this.idCategoriaSeleccionada === null) {
      Swal.fire('Campo Requerido', 'Seleccione una categoría.', 'warning');
      return;
    }

    if (this.idColorSeleccionado === null) {
      Swal.fire('Campo Requerido', 'Debe seleccionar un color obligatoriamente.', 'warning');
      return;
    }

    if (this.idMaterialSeleccionado === null) {
      Swal.fire('Campo Requerido', 'Debe seleccionar un material obligatoriamente.', 'warning');
      return;
    }

    const categoria = this.categorias.find(c => c.id_categoria === this.idCategoriaSeleccionada);
    const color = this.colores.find(c => c.id_color === this.idColorSeleccionado);
    const material = this.materiales.find(m => m.id_material === this.idMaterialSeleccionado);

    if (!categoria || !color || !material) {
      Swal.fire('Error', 'Los datos seleccionados no son válidos.', 'error');
      return;
    }

    this.productoActual.categoria = categoria;
    this.productoActual.color = color;
    this.productoActual.material = material;

    if (this.tallasSeleccionadas.length === 0) {
      Swal.fire('Tallas Requeridas', 'Seleccione al menos una talla.', 'warning');
      return;
    }

    const stockInvalido = this.tallasSeleccionadas.some(pt => pt.stock === null || pt.stock <= 0);
    if (stockInvalido) {
      Swal.fire('Stock Inválido', 'El stock de cada talla seleccionada debe ser mayor a 0.', 'warning');
      return;
    }

    this.productoActual.tallas = this.tallasSeleccionadas;

    if (this.editando) {
      this.actualizarProducto();
    } else {
      this.crearProducto();
    }
  }

  crearProducto(): void {
    this.productoService.crear(this.productoActual).subscribe({
      next: (productoCreado) => {
        this.productoActual.id_producto = productoCreado.id_producto;

        if (this.archivoSeleccionado && productoCreado.id_producto) {
          this.productoService.subirImagen(productoCreado.id_producto, this.archivoSeleccionado).subscribe({
            next: (imgRes) => {
              if (!this.productoActual.imagenes) this.productoActual.imagenes = [];
              this.productoActual.imagenes.push(imgRes);
              this.finalizarGuardado('¡Producto e imagen registrados correctamente!');
            },
            error: () => {
              this.finalizarGuardado('Producto guardado, pero la imagen no se pudo procesar.');
            }
          });
        } else {
          this.finalizarGuardado('¡Producto registrado correctamente!');
        }
      },
      error: (error) => {
        console.error('Error al registrar producto:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe un producto registrado con ese nombre.')
          : 'No se pudo registrar el producto.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarProducto(): void {
    const id = this.productoActual.id_producto;
    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID del producto.', 'error');
      return;
    }

    if (this.imagenesAEliminar.length > 0) {
      const promesasEliminacion = this.imagenesAEliminar.map(idImg => 
        this.productoService.eliminarImagen(id, idImg).toPromise()
      );

      Promise.all(promesasEliminacion).then(() => {
        this.procesarActualizacionProducto(id);
      }).catch(err => {
        console.error('Error procesando eliminaciones de fotos:', err);
        this.procesarActualizacionProducto(id);
      });
    } else {
      this.procesarActualizacionProducto(id);
    }
  }

  procesarActualizacionProducto(id: number): void {
    if (this.archivoSeleccionado) {
      this.productoService.subirImagen(id, this.archivoSeleccionado).subscribe({
        next: () => {
          this.ejecutarActualizacionBase(id);
        },
        error: () => {
          this.ejecutarActualizacionBase(id);
        }
      });
    } else {
      this.ejecutarActualizacionBase(id);
    }
  }

  ejecutarActualizacionBase(id: number): void {
    this.productoService.actualizar(id, this.productoActual).subscribe({
      next: () => {
        this.finalizarGuardado('¡Cambios guardados correctamente!');
      },
      error: (error) => {
        console.error('Error al actualizar producto:', error);
        Swal.fire('Error', 'No se pudo actualizar el producto.', 'error');
      }
    });
  }

  finalizarGuardado(mensaje: string): void {
    this.limpiarFotoPendiente();
    this.imagenesAEliminar = [];
    this.cerrarFormulario();
    this.cargarProductos();
    Swal.fire({
      icon: 'success',
      title: '¡Operación Exitosa!',
      text: mensaje,
      timer: 2000,
      showConfirmButton: false
    });
  }

  cambiarEstado(producto: Producto): void {
    if (!this.esAdministrador) return;

    const id = producto.id_producto;
    if (id === undefined) return;

    const accion = producto.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} el producto?`,
      text: `El producto "${producto.nombre}" cambiará de estado en el catálogo.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: producto.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.productoService.cambiarEstado(id).subscribe({
          next: () => {
            this.cargarProductos();
            Swal.fire({
              icon: 'success',
              title: '¡Operación Exitosa!',
              text: `Producto ${producto.estado ? 'desactivado' : 'activado'} correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error cambiando estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado del producto.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.imagenesAEliminar = [];
    this.limpiarFotoPendiente();
    this.cd.detectChanges();
  }

  // ==========================================
  // GESTIÓN DE TALLAS Y STOCK
  // ==========================================
  estaTallaSeleccionada(talla: Talla): boolean {
    return this.tallasSeleccionadas.some(pt => pt.talla.id_talla === talla.id_talla);
  }

  cambiarSeleccionTalla(talla: Talla): void {
    if (!this.esAdministrador) return;
    const index = this.tallasSeleccionadas.findIndex(pt => pt.talla.id_talla === talla.id_talla);

    if (index >= 0) {
      this.tallasSeleccionadas.splice(index, 1);
    } else {
      this.tallasSeleccionadas.push({
        id: { id_talla: talla.id_talla },
        talla: { ...talla },
        stock: 1
      });
    }
    this.cd.detectChanges();
  }

  obtenerProductoTalla(talla: Talla): ProductoTalla | undefined {
    return this.tallasSeleccionadas.find(pt => pt.talla.id_talla === talla.id_talla);
  }

  actualizarStock(talla: Talla, valor: number): void {
    if (!this.esAdministrador) return;
    const productoTalla = this.obtenerProductoTalla(talla);
    if (!productoTalla) return;

    productoTalla.stock = (valor === null || valor <= 0) ? 1 : Number(valor);
    this.cd.detectChanges();
  }

  // ==========================================
  // GESTIÓN DE IMÁGENES
  // ==========================================
  seleccionarImagenInstantanea(event: Event): void {
    if (!this.esAdministrador) return;

    if (this.productoActual.imagenes && this.productoActual.imagenes.length >= 3) {
      Swal.fire('Límite Alcanzado', 'Solo se permite un máximo de 3 imágenes por producto.', 'warning');
      this.limpiarFotoPendiente();
      return;
    }

    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const archivo = input.files[0];
    const tiposPermitidos = ['image/jpeg', 'image/png', 'image/webp'];

    if (!tiposPermitidos.includes(archivo.type)) {
      Swal.fire('Formato Inválido', 'Solo se permiten imágenes JPG, PNG o WEBP.', 'warning');
      this.limpiarFotoPendiente();
      return;
    }

    if (archivo.size > 5 * 1024 * 1024) {
      Swal.fire('Archivo Grande', 'La imagen no puede superar los 5 MB.', 'warning');
      this.limpiarFotoPendiente();
      return;
    }

    this.archivoSeleccionado = archivo;

    const lector = new FileReader();
    lector.onload = () => {
      this.vistaPreviaImagen = lector.result as string;
      this.cd.detectChanges();
    };
    lector.readAsDataURL(archivo);
  }

  limpiarFotoPendiente(): void {
    this.archivoSeleccionado = null;
    this.vistaPreviaImagen = null;
    if (this.fileInput && this.fileInput.nativeElement) {
      this.fileInput.nativeElement.value = '';
    }
    this.cd.detectChanges();
  }

  eliminarImagen(idImagen: number): void {
    if (!this.esAdministrador) return;

    if (idImagen) {
      this.imagenesAEliminar.push(idImagen);
    }

    this.productoActual.imagenes = this.productoActual.imagenes?.filter(img => img.idImagen !== idImagen) ?? [];
    this.cd.detectChanges();
  }
}