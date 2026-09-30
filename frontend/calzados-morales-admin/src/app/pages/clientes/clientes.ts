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
  forkJoin
} from 'rxjs';

import {
  PersonaNatural
} from '../../core/models/persona-natural';

import {
  PersonaJuridica
} from '../../core/models/persona-juridica';

import {
  PersonaNaturalService
} from '../../core/services/persona-natural';

import {
  PersonaJuridicaService
} from '../../core/services/persona-juridica';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';

type TipoCliente = 'NATURAL' | 'JURIDICA';
type FiltroTipo = 'TODOS' | 'NATURAL' | 'JURIDICA';

interface ClienteVista {
  id_cliente?: number;
  tipo: TipoCliente;
  documento: string;
  nombre: string;
  telefono: string;
  email: string;
  direccion: string;
  fecha_registro?: string;
  estado?: boolean;
  genero?: number | null; // 1: Masculino, 2: Femenino
  original: PersonaNatural | PersonaJuridica;
}

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './clientes.html',
  styleUrl: './clientes.css'
})
export class Clientes implements OnInit {

  clientes: ClienteVista[] = [];
  tipoCliente: TipoCliente = 'NATURAL';

  // Filtros y Paginación
  busqueda: string = '';
  filtroTipo: FiltroTipo = 'TODOS';
  paginaActual: number = 1;
  itemsPorPagina: number = 5;

  naturalActual: PersonaNatural = {
    dni: '',
    nombre: '',
    apellido: '',
    genero: null,
    direccion: '',
    telefono: '',
    email: '',
    estado: true
  };

  juridicaActual: PersonaJuridica = {
    ruc: '',
    razonSocial: '',
    repreLegal: '',
    direccion: '',
    telefono: '',
    email: '',
    estado: true
  };

  mostrarFormulario = false;
  editando = false;
  cargando = false;

  // Permiso habilitado para ADMINISTRADOR y VENDEDOR en Clientes
  esPermitidoCRUD: boolean = true;

  constructor(
    private naturalService: PersonaNaturalService,
    private juridicaService: PersonaJuridicaService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {
    const sesion = this.authService.obtenerSesion();
    const rolUpper = sesion?.rol?.toUpperCase() || '';
    
    // Tanto ADMINISTRADOR como VENDEDOR pueden gestionar Clientes
    this.esPermitidoCRUD = rolUpper === 'ADMINISTRADOR' || rolUpper === 'ADMIN' || rolUpper === 'VENDEDOR';
  }

  ngOnInit(): void {
    this.cargarClientes();
  }

  cargarClientes(): void {
    this.cargando = true;
    this.cd.detectChanges();

    forkJoin({
      naturales: this.naturalService.listar(),
      juridicas: this.juridicaService.listar()
    }).subscribe({
      next: (respuesta) => {
        const naturales: ClienteVista[] = respuesta.naturales.map(persona => ({
          id_cliente: persona.id_cliente,
          tipo: 'NATURAL',
          documento: persona.dni,
          nombre: `${persona.nombre} ${persona.apellido}`,
          telefono: persona.telefono,
          email: persona.email,
          direccion: persona.direccion,
          fecha_registro: persona.fecha_registro,
          estado: persona.estado,
          genero: persona.genero,
          original: persona
        }));

        const juridicas: ClienteVista[] = respuesta.juridicas.map(persona => ({
          id_cliente: persona.id_cliente,
          tipo: 'JURIDICA',
          documento: persona.ruc,
          nombre: persona.razonSocial,
          telefono: persona.telefono,
          email: persona.email,
          direccion: persona.direccion,
          fecha_registro: persona.fecha_registro,
          estado: persona.estado,
          original: persona
        }));

        this.clientes = [...naturales, ...juridicas].sort(
          (a, b) => (a.id_cliente ?? 0) - (b.id_cliente ?? 0)
        );

        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error cargando clientes:', error);
        this.cargando = false;
        this.cd.detectChanges();
        Swal.fire('Error', 'No se pudieron cargar los clientes del sistema.', 'error');
      }
    });
  }

  // ==========================================
  // LÓGICA DE BÚSQUEDA, FILTRO Y PAGINACIÓN
  // ==========================================
  get clientesFiltrados(): ClienteVista[] {
    const termino = this.busqueda.toLowerCase().trim();
    return this.clientes.filter(c => {
      const cumpleTipo = this.filtroTipo === 'TODOS' || c.tipo === this.filtroTipo;
      const cumpleBusqueda = 
        c.nombre.toLowerCase().includes(termino) || 
        c.documento.toLowerCase().includes(termino) ||
        c.email.toLowerCase().includes(termino) ||
        c.telefono.includes(termino);
      
      return cumpleTipo && cumpleBusqueda;
    });
  }

  get clientesPaginados(): ClienteVista[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;
    return this.clientesFiltrados.slice(inicio, inicio + this.itemsPorPagina);
  }

  get totalPaginas(): number {
    return Math.ceil(this.clientesFiltrados.length / this.itemsPorPagina) || 1;
  }

  cambiarPagina(nuevaPagina: number): void {
    if (nuevaPagina >= 1 && nuevaPagina <= this.totalPaginas) {
      this.paginaActual = nuevaPagina;
      this.cd.detectChanges();
    }
  }

  cambiarFiltroTipo(nuevoFiltro: FiltroTipo): void {
    this.filtroTipo = nuevoFiltro;
    this.paginaActual = 1;
    this.cd.detectChanges();
  }

  limpiarBuscador(): void {
    this.busqueda = '';
    this.paginaActual = 1;
    this.cd.detectChanges();
  }

  formatearTelefono(telefono: string): string {
    if (!telefono) return '';
    const num = telefono.replace(/\D/g, '');
    if (num.length === 9) {
      return `${num.substring(0, 3)} ${num.substring(3, 6)} ${num.substring(6, 9)}`;
    }
    return telefono;
  }

  // ==========================================
  // RESTRICCIONES DE TECLADO (UX)
  // ==========================================
  validarSoloNumeros(event: KeyboardEvent): void {
    const charCode = event.which ? event.which : event.keyCode;
    if (charCode < 48 || charCode > 57) {
      event.preventDefault();
    }
  }

  validarSoloLetras(event: KeyboardEvent): void {
    const regex = /^[a-zA-Za-zA-ZáéíóúÁÉÍÓÚñÑ\s]$/;
    if (!regex.test(event.key)) {
      event.preventDefault();
    }
  }

  // ==========================================
  // LÓGICA DE FORMULARIO
  // ==========================================
  nuevoCliente(): void {
    if (!this.esPermitidoCRUD) return;

    this.tipoCliente = 'NATURAL';
    this.naturalActual = {
      dni: '', nombre: '', apellido: '', genero: null,
      direccion: '', telefono: '', email: '', estado: true
    };
    this.juridicaActual = {
      ruc: '', razonSocial: '', repreLegal: '',
      direccion: '', telefono: '', email: '', estado: true
    };

    this.editando = false;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  editarCliente(cliente: ClienteVista): void {
    if (!this.esPermitidoCRUD || !cliente.estado) return;

    this.tipoCliente = cliente.tipo;

    if (cliente.tipo === 'NATURAL') {
      const persona = cliente.original as PersonaNatural;
      this.naturalActual = { ...persona };
    } else {
      const persona = cliente.original as PersonaJuridica;
      this.juridicaActual = { ...persona };
    }

    this.editando = true;
    this.mostrarFormulario = true;
    this.cd.detectChanges();
  }

  guardar(): void {
    if (!this.esPermitidoCRUD) return;

    if (this.tipoCliente === 'NATURAL') {
      if (!this.validarNatural()) return;
      this.editando ? this.actualizarNatural() : this.crearNatural();
    } else {
      if (!this.validarJuridica()) return;
      this.editando ? this.actualizarJuridica() : this.crearJuridica();
    }
  }

  validarNatural(): boolean {
    const p = this.naturalActual;
    if (!/^\d{8}$/.test(p.dni)) {
      Swal.fire('Atención', 'El DNI debe tener exactamente 8 dígitos numéricos.', 'warning');
      return false;
    }
    if (p.nombre.trim().length < 2 || /\d/.test(p.nombre)) {
      Swal.fire('Atención', 'Ingrese un nombre válido (solo letras).', 'warning');
      return false;
    }
    if (p.apellido.trim().length < 2 || /\d/.test(p.apellido)) {
      Swal.fire('Atención', 'Ingrese un apellido válido (solo letras).', 'warning');
      return false;
    }
    if (p.genero === null) {
      Swal.fire('Atención', 'Seleccione un género.', 'warning');
      return false;
    }
    return this.validarDatosComunes(p);
  }

  validarJuridica(): boolean {
    const p = this.juridicaActual;
    if (!/^\d{11}$/.test(p.ruc)) {
      Swal.fire('Atención', 'El RUC debe contener exactamente 11 dígitos numéricos.', 'warning');
      return false;
    }
    if (!p.razonSocial.trim()) {
      Swal.fire('Atención', 'Ingrese la razón social.', 'warning');
      return false;
    }
    if (!p.repreLegal.trim()) {
      Swal.fire('Atención', 'Ingrese el representante legal.', 'warning');
      return false;
    }
    return this.validarDatosComunes(p);
  }

  validarDatosComunes(cliente: { direccion: string; telefono: string; email: string; }): boolean {
    if (!cliente.direccion.trim()) {
      Swal.fire('Atención', 'Ingrese la dirección.', 'warning');
      return false;
    }
    if (!/^\d{9}$/.test(cliente.telefono)) {
      Swal.fire('Atención', 'El teléfono celular debe tener exactamente 9 dígitos numéricos.', 'warning');
      return false;
    }
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(cliente.email)) {
      Swal.fire('Atención', 'Ingrese un correo electrónico válido.', 'warning');
      return false;
    }
    return true;
  }

  // ==========================================
  // OPERACIONES CRUD
  // ==========================================
  crearNatural(): void {
    this.naturalService.crear(this.naturalActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarClientes();
        Swal.fire({ icon: 'success', title: '¡Registrado!', text: 'Persona natural guardada correctamente.', timer: 2000, showConfirmButton: false });
      },
      error: (error) => this.manejarError(error, 'No se pudo registrar la persona natural.')
    });
  }

  actualizarNatural(): void {
    const id = this.naturalActual.id_cliente;
    if (id === undefined) return;

    this.naturalService.actualizar(id, this.naturalActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarClientes();
        Swal.fire({ icon: 'success', title: '¡Actualizado!', text: 'Datos guardados correctamente.', timer: 2000, showConfirmButton: false });
      },
      error: (error) => this.manejarError(error, 'No se pudo actualizar la persona natural.')
    });
  }

  crearJuridica(): void {
    this.juridicaService.crear(this.juridicaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarClientes();
        Swal.fire({ icon: 'success', title: '¡Registrado!', text: 'Empresa guardada correctamente.', timer: 2000, showConfirmButton: false });
      },
      error: (error) => this.manejarError(error, 'No se pudo registrar la empresa.')
    });
  }

  actualizarJuridica(): void {
    const id = this.juridicaActual.id_cliente;
    if (id === undefined) return;

    this.juridicaService.actualizar(id, this.juridicaActual).subscribe({
      next: () => {
        this.cerrarFormulario();
        this.cargarClientes();
        Swal.fire({ icon: 'success', title: '¡Actualizado!', text: 'Datos guardados correctamente.', timer: 2000, showConfirmButton: false });
      },
      error: (error) => this.manejarError(error, 'No se pudo actualizar la empresa.')
    });
  }

  cambiarEstado(cliente: ClienteVista): void {
    if (!this.esPermitidoCRUD) return;

    const id = cliente.id_cliente;
    if (id === undefined) return;

    const accion = cliente.estado ? 'desactivar' : 'activar';

    Swal.fire({
      title: `¿Deseas ${accion} al cliente?`,
      text: `El cliente "${cliente.nombre}" cambiará de estado en el sistema.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: cliente.estado ? '#ef4444' : '#22c55e',
      cancelButtonColor: '#64748b',
      confirmButtonText: `Sí, ${accion}`,
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        if (cliente.tipo === 'NATURAL') {
          this.naturalService.cambiarEstado(id).subscribe({
            next: () => {
              this.cargarClientes();
              Swal.fire({ icon: 'success', title: '¡Hecho!', text: `Cliente ${accion}do correctamente.`, timer: 2000, showConfirmButton: false });
            },
            error: (error) => this.manejarError(error, 'No se pudo cambiar el estado.')
          });
        } else {
          this.juridicaService.cambiarEstado(id).subscribe({
            next: () => {
              this.cargarClientes();
              Swal.fire({ icon: 'success', title: '¡Hecho!', text: `Cliente ${accion}do correctamente.`, timer: 2000, showConfirmButton: false });
            },
            error: (error) => this.manejarError(error, 'No se pudo cambiar el estado.')
          });
        }
      }
    });
  }

  manejarError(error: any, mensajeDefecto: string): void {
    console.error(error);
    let msjFinal = mensajeDefecto;
    if (error.status === 409) {
      msjFinal = typeof error.error === 'string' ? error.error : mensajeDefecto;
    } else if (error.status === 400) {
      msjFinal = 'Verifique los datos ingresados.';
    }
    Swal.fire('Error', msjFinal, 'error');
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
    this.editando = false;
    this.cd.detectChanges();
  }
}