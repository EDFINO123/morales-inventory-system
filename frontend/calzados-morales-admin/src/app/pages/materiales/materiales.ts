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
  Material
} from '../../core/models/material';

import {
  MaterialService
} from '../../core/services/material';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

@Component({
  selector: 'app-materiales',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './materiales.html',
  styleUrl: './materiales.css'
})
export class Materiales implements OnInit {

  materiales: Material[] = [];

  // Paginación y Buscador
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  materialActual: Material = {
    nombre: '',
    estado: true
  };

  mostrarFormulario = false;
  editando = false;
  cargando = false;

  // Permisos por Rol
  esPermitidoCRUD: boolean = true;

  constructor(
    private materialService: MaterialService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor')) {
      this.esPermitidoCRUD = false;
    }
  }

  ngOnInit(): void {
    this.cargarMateriales();
  }

  cargarMateriales(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.materialService.listar().subscribe({
      next: (datos) => {
        this.materiales = datos;
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error al obtener materiales:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar los materiales del sistema.', 'error');
      }
    });
  }

  // ==========================================
  // LÓGICA DE BÚSQUEDA Y PAGINACIÓN
  // ==========================================
  get materialesFiltrados(): Material[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.materiales.filter(m => 
      m.nombre.toLowerCase().includes(termino)
    );
  }

  get materialesPaginados(): Material[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.materialesFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.materialesFiltrados.length / this.itemsPorPagina) || 1;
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
    const regex = /^[a-zA-Za-zA-ZáéíóúÁÉÍÓÚñÑ\s\/]$/;
    if (!regex.test(event.key)) {
      event.preventDefault();
    }
  }

  // ==========================================
  // LÓGICA DE FORMULARIO
  // ==========================================
  nuevoMaterial(): void {
    if (!this.esPermitidoCRUD) return;

    this.materialActual = {
      nombre: '',
      estado: true
    };

    this.editando = false;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  editarMaterial(material: Material): void {
    if (!this.esPermitidoCRUD || !material.estado) return;

    this.materialActual = { 
      ...material,
      nombre: material.nombre ? material.nombre.trim() : ''
    };
    this.editando = true;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    const nombre = this.materialActual.nombre.trim();

    if (!nombre) {
      Swal.fire('Campo Requerido', 'Debes ingresar el nombre del material.', 'warning');
      return;
    }

    if (/\d/.test(nombre)) {
      Swal.fire('Formato Inválido', 'El nombre del material no debe contener números.', 'warning');
      return;
    }

    this.materialActual.nombre = nombre;

    if (this.editando) {
      this.actualizarMaterial();
    } else {
      this.crearMaterial();
    }
  }

  crearMaterial(): void {
    this.materialService.crear(this.materialActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarMateriales();
        Swal.fire({
          icon: 'success',
          title: '¡Registrado!',
          text: 'Material guardado correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al registrar material:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe un material con ese nombre.')
          : 'No se pudo registrar el material.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarMaterial(): void {
    const id = this.materialActual.id_material;

    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID del material.', 'error');
      return;
    }

    this.materialService.actualizar(id, this.materialActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarMateriales();
        Swal.fire({
          icon: 'success',
          title: '¡Actualizado!',
          text: 'Material actualizado correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al actualizar material:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe otro material con ese nombre.')
          : 'No se pudo actualizar el material.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  cambiarEstado(material: Material): void {
    if (!this.esPermitidoCRUD) return;

    const id = material.id_material;
    if (id === undefined) return;

    const accion = material.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} el material?`,
      text: `El material "${material.nombre}" cambiará de estado en el sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: material.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.materialService.cambiarEstado(id).subscribe({
          next: () => {
            this.cargarMateriales();
            Swal.fire({
              icon: 'success',
              title: '¡Hecho!',
              text: `Material ${accion}do correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error al cambiar estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado del material.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.materialActual = {
      nombre: '',
      estado: true
    };
    this.cd.detectChanges();
  }
}