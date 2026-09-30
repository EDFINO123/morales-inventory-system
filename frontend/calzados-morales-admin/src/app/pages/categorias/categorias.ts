import {
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';

import {
  CommonModule
} from '@angular/common';

import {
  FormsModule
} from '@angular/forms';

import {
  Categoria
} from '../../core/models/categoria';

import {
  CategoriaService
} from '../../core/services/categoria';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

@Component({
  selector: 'app-categorias',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './categorias.html',
  styleUrl: './categorias.css'
})
export class Categorias implements OnInit {

  categorias: Categoria[] = [];

  // Paginación y Buscador
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  categoriaActual: Categoria = {
    nombre: '',
    estado: true
  };

  mostrarFormulario = false;
  editando = false;
  cargando = false;

  // Control de Permisos por Rol
  esPermitidoCRUD: boolean = true;

  constructor(
    private categoriaService: CategoriaService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor')) {
      this.esPermitidoCRUD = false;
    }
  }

  ngOnInit(): void {
    this.cargarCategorias();
  }

  cargarCategorias(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.categoriaService.listar().subscribe({
      next: (datos) => {
        this.categorias = datos;
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error al obtener categorías:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar las categorías del sistema.', 'error');
      }
    });
  }

  // ==========================================
  // LÓGICA DE BÚSQUEDA Y PAGINACIÓN
  // ==========================================
  get categoriasFiltradas(): Categoria[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.categorias.filter(c => 
      c.nombre.toLowerCase().includes(termino)
    );
  }

  get categoriasPaginadas(): Categoria[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.categoriasFiltradas.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.categoriasFiltradas.length / this.itemsPorPagina) || 1;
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
  // RESTRICCIONES Y VALIDACIONES (UX)
  // ==========================================
  validarSoloLetras(event: KeyboardEvent): void {
    const regex = /^[a-zA-Za-zA-ZáéíóúÁÉÍÓÚñÑ\s]$/;
    if (!regex.test(event.key)) {
      event.preventDefault();
    }
  }

  // ==========================================
  // LÓGICA DE FORMULARIO
  // ==========================================
  nuevaCategoria(): void {
    if (!this.esPermitidoCRUD) return;

    this.categoriaActual = {
      nombre: '',
      estado: true
    };

    this.editando = false;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  editarCategoria(categoria: Categoria): void {
    if (!this.esPermitidoCRUD || !categoria.estado) return;

    this.categoriaActual = { ...categoria };
    this.editando = true;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    const nombre = this.categoriaActual.nombre.trim();

    if (!nombre) {
      Swal.fire('Campo Requerido', 'Debes ingresar el nombre de la categoría.', 'warning');
      return;
    }

    if (/\d/.test(nombre)) {
      Swal.fire('Formato Inválido', 'El nombre de la categoría no debe contener números.', 'warning');
      return;
    }

    this.categoriaActual.nombre = nombre;

    if (this.editando) {
      this.actualizarCategoria();
    } else {
      this.crearCategoria();
    }
  }

  crearCategoria(): void {
    this.categoriaService.crear(this.categoriaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarCategorias();
        Swal.fire({
          icon: 'success',
          title: '¡Registrado!',
          text: 'Categoría guardada correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al registrar:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe una categoría con ese nombre.')
          : 'No se pudo registrar la categoría.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarCategoria(): void {
    const id = this.categoriaActual.id_categoria;

    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID de la categoría.', 'error');
      return;
    }

    this.categoriaService.actualizar(id, this.categoriaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarCategorias();
        Swal.fire({
          icon: 'success',
          title: '¡Actualizado!',
          text: 'Categoría actualizada correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al actualizar:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe otra categoría con ese nombre.')
          : 'No se pudo actualizar la categoría.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  desactivarCategoria(categoria: Categoria): void {
    if (!this.esPermitidoCRUD) return;

    const id = categoria.id_categoria;
    if (id === undefined) return;

    const accion = categoria.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} la categoría?`,
      text: `La categoría "${categoria.nombre}" cambiará de estado en el sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: categoria.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.categoriaService.desactivar(id).subscribe({
          next: () => {
            this.cargarCategorias();
            Swal.fire({
              icon: 'success',
              title: '¡Hecho!',
              text: `Categoría ${accion}da correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error al cambiar estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado de la categoría.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.categoriaActual = {
      nombre: '',
      estado: true
    };
    this.cd.detectChanges();
  }
}