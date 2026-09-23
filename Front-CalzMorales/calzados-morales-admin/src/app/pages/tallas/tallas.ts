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
  Talla
} from '../../core/models/talla';

import {
  TallaService
} from '../../core/services/talla';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

@Component({
  selector: 'app-tallas',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './tallas.html',
  styleUrl: './tallas.css'
})
export class Tallas implements OnInit {

  tallas: Talla[] = [];

  // Paginación y Buscador
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  // Tallas agrupadas por público objetivo
  tallasInfantil: number[] = [25, 26, 27, 28, 29, 30, 31, 32];
  tallasJuvenil: number[] = [33, 34, 35, 36];
  tallasAdulto: number[] = [37, 38, 39, 40, 41, 42, 43];

  tallaActual: Talla = {
    nombre: '',
    estado: true
  };

  mostrarFormulario = false;
  editando = false;
  cargando = false;

  // Control de Permisos por Rol
  esPermitidoCRUD: boolean = true;

  constructor(
    private tallaService: TallaService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor')) {
      this.esPermitidoCRUD = false;
    }
  }

  ngOnInit(): void {
    this.cargarTallas();
  }

  cargarTallas(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.tallaService.listar().subscribe({
      next: (datos) => {
        this.tallas = datos.sort((a, b) => {
          const numA = parseInt(a.nombre, 10) || 0;
          const numB = parseInt(b.nombre, 10) || 0;
          return numA - numB;
        });
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error al obtener tallas:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar las tallas del sistema.', 'error');
      }
    });
  }

  // ==========================================
  // LÓGICA DE SEGMENTACIÓN (PUBLICO OBJETIVO)
  // ==========================================
  obtenerCategoriaTalla(nombreTalla: string): { texto: string; clase: string } {
    const num = parseInt(nombreTalla, 10);
    if (isNaN(num)) return { texto: 'General', clase: 'badge-categoria-general' };

    if (num >= 25 && num <= 32) {
      return { texto: 'Infantil / Niña', clase: 'badge-categoria-infantil' };
    } else if (num >= 33 && num <= 36) {
      return { texto: 'Juvenil', clase: 'badge-categoria-juvenil' };
    } else if (num >= 37 && num <= 43) {
      return { texto: 'Adulto', clase: 'badge-categoria-adulto' };
    }
    return { texto: 'General', clase: 'badge-categoria-general' };
  }

  // Verificar si la talla ya fue creada para deshabilitar el chip
  estaTallaRegistrada(valor: number): boolean {
    if (this.editando) return false;
    return this.tallas.some(t => t.nombre.toString().trim() === valor.toString());
  }

  // ==========================================
  // LÓGICA DE BÚSQUEDA Y PAGINACIÓN
  // ==========================================
  get tallasFiltrados(): Talla[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.tallas.filter(t => 
      t.nombre.toLowerCase().includes(termino)
    );
  }

  get tallasPaginadas(): Talla[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.tallasFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.tallasFiltrados.length / this.itemsPorPagina) || 1;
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
  // RESTRICCIONES DE TECLADO Y SELECCIÓN (UX)
  // ==========================================
  validarSoloNumeros(event: KeyboardEvent): void {
    const charCode = event.which ? event.which : event.keyCode;
    if (charCode < 48 || charCode > 57) {
      event.preventDefault();
    }
  }

  seleccionarTallaRapida(valor: number): void {
    if (!this.esPermitidoCRUD || this.estaTallaRegistrada(valor)) return;
    this.tallaActual.nombre = valor.toString();
    this.cd.detectChanges();
  }

  esTallaSeleccionada(valor: number): boolean {
    if (!this.tallaActual || !this.tallaActual.nombre) return false;
    return this.tallaActual.nombre.toString().trim() === valor.toString();
  }

  // ==========================================
  // LÓGICA DE FORMULARIO CON LÍMITES PERÚ (25 a 43)
  // ==========================================
  nuevaTalla(): void {
    if (!this.esPermitidoCRUD) return;

    this.tallaActual = {
      nombre: '',
      estado: true
    };

    this.editando = false;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  editarTalla(talla: Talla): void {
    if (!this.esPermitidoCRUD || !talla.estado) return;

    this.tallaActual = { 
      ...talla,
      nombre: talla.nombre ? talla.nombre.toString().trim() : ''
    };
    this.editando = true;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    const nombre = this.tallaActual.nombre.trim();

    if (!nombre) {
      Swal.fire('Campo Requerido', 'Debes ingresar el número de talla.', 'warning');
      return;
    }

    const numeroTalla = parseInt(nombre, 10);

    if (isNaN(numeroTalla) || numeroTalla < 25 || numeroTalla > 43) {
      Swal.fire(
        'Talla Fuera de Rango', 
        'El tallaje en Perú debe estar comprendido entre la talla 25 (Niña/Niño) y la talla 43.', 
        'warning'
      );
      return;
    }

    this.tallaActual.nombre = numeroTalla.toString();

    if (this.editando) {
      this.actualizarTalla();
    } else {
      this.crearTalla();
    }
  }

  crearTalla(): void {
    this.tallaService.crear(this.tallaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarTallas();
        Swal.fire({
          icon: 'success',
          title: '¡Registrada!',
          text: 'Talla guardada correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al registrar talla:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe la talla ingresada.')
          : 'No se pudo registrar la talla.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarTalla(): void {
    const id = this.tallaActual.id_talla;

    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID de la talla.', 'error');
      return;
    }

    this.tallaService.actualizar(id, this.tallaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarTallas();
        Swal.fire({
          icon: 'success',
          title: '¡Actualizada!',
          text: 'Talla actualizada correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al actualizar talla:', error);
        const msj = error.status === 409 
          ? (typeof error.error === 'string' ? error.error : 'Ya existe otra talla con ese valor.')
          : 'No se pudo actualizar la talla.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  cambiarEstado(talla: Talla): void {
    if (!this.esPermitidoCRUD) return;

    const id = talla.id_talla;
    if (id === undefined) return;

    const accion = talla.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} la talla?`,
      text: `La talla "${talla.nombre}" cambiará de estado en el sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: talla.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.tallaService.cambiarEstado(id).subscribe({
          next: () => {
            this.cargarTallas();
            Swal.fire({
              icon: 'success',
              title: '¡Hecho!',
              text: `Talla ${accion}da correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error al cambiar estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado de la talla.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.tallaActual = {
      nombre: '',
      estado: true
    };
    this.cd.detectChanges();
  }
}