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
  Color
} from '../../core/models/color';

import {
  ColorService
} from '../../core/services/color';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

interface ColorExtendido extends Color {
  codigoHex?: string;
}

@Component({
  selector: 'app-colores',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './colores.html',
  styleUrl: './colores.css'
})
export class Colores implements OnInit {

  colores: ColorExtendido[] = [];

  // Paginación y Buscador
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  colorActual: ColorExtendido = {
    nombre: '',
    codigoHex: '#2563eb',
    estado: true
  };

  mostrarFormulario = false;
  editando = false;
  cargando = false;

  // Permisos por Rol
  esPermitidoCRUD: boolean = true;

  constructor(
    private colorService: ColorService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor')) {
      this.esPermitidoCRUD = false;
    }
  }

  ngOnInit(): void {
    this.cargarColores();
  }

  cargarColores(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.colorService.listar().subscribe({
      next: (datos: ColorExtendido[]) => {
        this.colores = datos;
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error al obtener colores:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar los colores del sistema.', 'error');
      }
    });
  }

  // ==========================================
  // LÓGICA DE BÚSQUEDA Y PAGINACIÓN
  // ==========================================
  get coloresFiltrados(): ColorExtendido[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.colores.filter(c => 
      c.nombre.toLowerCase().includes(termino)
    );
  }

  get coloresPaginados(): ColorExtendido[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.coloresFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.coloresFiltrados.length / this.itemsPorPagina) || 1;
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

  obtenerHex(color: ColorExtendido): string {
    return color.codigoHex || '#2563eb';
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
  nuevoColor(): void {
    if (!this.esPermitidoCRUD) return;

    this.colorActual = {
      nombre: '',
      codigoHex: '#2563eb',
      estado: true
    };

    this.editando = false;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  editarColor(color: ColorExtendido): void {
    if (!this.esPermitidoCRUD || !color.estado) return;

    this.colorActual = { 
      ...color,
      codigoHex: color.codigoHex || '#2563eb'
    };
    this.editando = true;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    const nombre = this.colorActual.nombre.trim();

    if (!nombre) {
      Swal.fire('Campo Requerido', 'Debes ingresar el nombre del color.', 'warning');
      return;
    }

    if (/\d/.test(nombre)) {
      Swal.fire('Formato Inválido', 'El nombre del color no debe contener números.', 'warning');
      return;
    }

    this.colorActual.nombre = nombre;

    if (this.editando) {
      this.actualizarColor();
    } else {
      this.crearColor();
    }
  }

  crearColor(): void {
    this.colorService.crear(this.colorActual as Color).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarColores();
        Swal.fire({
          icon: 'success',
          title: '¡Registrado!',
          text: 'Color guardado correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al registrar color:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe un color con ese nombre.')
          : 'No se pudo registrar el color.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarColor(): void {
    const id = this.colorActual.id_color;

    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID del color.', 'error');
      return;
    }

    this.colorService.actualizar(id, this.colorActual as Color).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarColores();
        Swal.fire({
          icon: 'success',
          title: '¡Actualizado!',
          text: 'Color actualizado correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al actualizar:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe otro color con ese nombre.')
          : 'No se pudo actualizar el color.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  cambiarEstado(color: ColorExtendido): void {
    if (!this.esPermitidoCRUD) return;

    const id = color.id_color;
    if (id === undefined) return;

    const accion = color.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} el color?`,
      text: `El color "${color.nombre}" cambiará de estado en el sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: color.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.colorService.cambiarEstado(id).subscribe({
          next: () => {
            this.cargarColores();
            Swal.fire({
              icon: 'success',
              title: '¡Hecho!',
              text: `Color ${accion}do correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error al cambiar estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado del color.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.colorActual = {
      nombre: '',
      codigoHex: '#2563eb',
      estado: true
    };
    this.cd.detectChanges();
  }
}