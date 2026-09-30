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
  Usuario
} from '../../core/models/usuario';

import {
  Rol
} from '../../core/models/rol';

import {
  UsuarioService
} from '../../core/services/usuario';

import {
  RolService
} from '../../core/services/rol';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.css'
})
export class Usuarios implements OnInit {

  usuarios: Usuario[] = [];
  roles: Rol[] = [];

  // Paginación y Búsqueda
  busqueda: string = '';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  usuarioActual: Usuario = {
    nombre: '',
    usuario: '',
    clave: '',
    estado: true,
    rol: null
  };

  idRolSeleccionado: number | null = null;

  mostrarFormulario = false;
  editando = false;
  cargando = false;
  mostrarClave = false;

  // Permisos por Rol
  esPermitidoCRUD: boolean = true;

  constructor(
    private usuarioService: UsuarioService,
    private rolService: RolService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    if (sesion && (sesion.rol === 'VENDEDOR' || sesion.rol === 'Vendedor')) {
      this.esPermitidoCRUD = false;
    }
  }

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargarUsuarios();
    this.cargarRoles();
  }

  cargarUsuarios(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.usuarioService.listar().subscribe({
      next: (datos) => {
        this.usuarios = datos;
        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error usuarios:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire({
          icon: 'error',
          title: 'Error de carga',
          text: 'No se pudieron cargar los usuarios del sistema.'
        });
      }
    });
  }

  cargarRoles(): void {
    this.rolService.listar().subscribe({
      next: (datos) => {
        this.roles = datos;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error roles:', error);
      }
    });
  }

  // Lógica de filtrado y paginación
  get usuariosFiltrados(): Usuario[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.usuarios.filter(u => 
      u.nombre.toLowerCase().includes(termino) || 
      u.usuario.toLowerCase().includes(termino)
    );
  }

  get usuariosPaginados(): Usuario[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.usuariosFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.usuariosFiltrados.length / this.itemsPorPagina) || 1;
  }

  cambiarPagina(nuevaPagina: number): void {
    if (nuevaPagina >= 1 && nuevaPagina <= this.totalPaginas) {
      this.paginaActual = nuevaPagina;
      this.cd.detectChanges();
    }
  }

  nuevoUsuario(): void {
    if (!this.esPermitidoCRUD) return;

    this.usuarioActual = {
      nombre: '',
      usuario: '',
      clave: '',
      estado: true,
      rol: null
    };

    this.idRolSeleccionado = null;
    this.editando = false;
    this.mostrarFormulario = true;
    this.mostrarClave = false;
    this.cd.detectChanges();
  }

  editarUsuario(usuario: Usuario): void {
    if (!this.esPermitidoCRUD || !usuario.estado) return;

    this.usuarioActual = {
      ...usuario,
      clave: '' // Dejamos la clave vacía a propósito al editar para que el usuario decida si la cambia o no
    };

    this.idRolSeleccionado = usuario.rol?.id_rol ?? null;
    this.editando = true;
    this.mostrarFormulario = true;
    this.mostrarClave = false;
    this.cd.detectChanges();
  }

  toggleMostrarClave(): void {
    this.mostrarClave = !this.mostrarClave;
    this.cd.detectChanges();
  }

  validarSoloLetras(event: KeyboardEvent): void {
    const regex = /^[a-zA-Za-zA-ZáéíóúÁÉÍÓÚñÑ\s]$/;
    if (!regex.test(event.key)) {
      event.preventDefault();
    }
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    const nombre = this.usuarioActual.nombre.trim();
    const nombreUsuario = this.usuarioActual.usuario.trim();

    if (!nombre) {
      Swal.fire('Campo Requerido', 'Ingrese el nombre del usuario.', 'warning');
      return;
    }

    if (/\d/.test(nombre)) {
      Swal.fire('Formato Inválido', 'El nombre completo no debe contener números.', 'warning');
      return;
    }

    if (!nombreUsuario) {
      Swal.fire('Campo Requerido', 'Ingrese el nombre de usuario.', 'warning');
      return;
    }

    // Si es un usuario nuevo, la contraseña es obligatoria
    if (!this.editando && !this.usuarioActual.clave?.trim()) {
      Swal.fire('Campo Requerido', 'Ingrese una contraseña para el nuevo usuario.', 'warning');
      return;
    }

    if (this.idRolSeleccionado === null) {
      Swal.fire('Campo Requerido', 'Seleccione un rol.', 'warning');
      return;
    }

    const rol = this.roles.find(r => r.id_rol === this.idRolSeleccionado);

    if (!rol) {
      Swal.fire('Rol Inválido', 'El rol seleccionado no existe.', 'error');
      return;
    }

    this.usuarioActual.nombre = nombre;
    this.usuarioActual.usuario = nombreUsuario;
    this.usuarioActual.rol = rol;

    if (this.editando) {
      this.actualizarUsuario();
    } else {
      this.crearUsuario();
    }
  }

  crearUsuario(): void {
    this.usuarioService.crear(this.usuarioActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarUsuarios();
        Swal.fire({
          icon: 'success',
          title: '¡Usuario Registrado!',
          text: 'El nuevo usuario fue creado exitosamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error al registrar usuario:', error);
        const msj = error.status === 409 ? (error.error?.error || 'Ese nombre de usuario ya existe.') : 'No se pudo registrar el usuario.';
        Swal.fire('Error', msj, 'error');
      }
    });
  }

  actualizarUsuario(): void {
    const id = this.usuarioActual.id_usuario;

    if (id === undefined) {
      Swal.fire('Error', 'No se encontró el ID del usuario.', 'error');
      return;
    }

    // Si el campo de contraseña está vacío al editar, enviamos null o undefined 
    // para que el backend sepa que NO debe sobrescribir la clave anterior.
    const datosAEnviar = { ...this.usuarioActual };
    if (!datosAEnviar.clave || datosAEnviar.clave.trim() === '') {
      datosAEnviar.clave = ''; // El backend ya está preparado para ignorarla si viene vacía o nula
    }

    this.usuarioService.actualizar(id, datosAEnviar).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarUsuarios();
        Swal.fire({
          icon: 'success',
          title: '¡Usuario Actualizado!',
          text: 'Los cambios se guardaron correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (error) => {
        console.error('Error actualizando usuario:', error);
        Swal.fire('Error', 'No se pudo actualizar el usuario.', 'error');
      }
    });
  }

  cambiarEstado(usuario: Usuario): void {
    if (!this.esPermitidoCRUD) return;

    const id = usuario.id_usuario;
    if (id === undefined) return;

    const accion = usuario.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} al usuario?`,
      text: `El usuario "${usuario.usuario}" cambiará su estado de acceso al sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: usuario.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.usuarioService.cambiarEstado(id).subscribe({
          next: () => {
            this.cargarUsuarios();
            Swal.fire({
              icon: 'success',
              title: '¡Operación Exitosa!',
              text: `Usuario ${usuario.estado ? 'desactivado' : 'activado'} correctamente.`,
              timer: 2000,
              showConfirmButton: false
            });
          },
          error: (error) => {
            console.error('Error cambiando estado:', error);
            Swal.fire('Error', 'No se pudo cambiar el estado del usuario.', 'error');
          }
        });
      }
    });
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.mostrarClave = false;
    this.idRolSeleccionado = null;

    this.usuarioActual = {
      nombre: '',
      usuario: '',
      clave: '',
      estado: true,
      rol: null
    };

    this.cd.detectChanges();
  }
}