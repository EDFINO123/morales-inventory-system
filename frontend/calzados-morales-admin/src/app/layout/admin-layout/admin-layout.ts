import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet
} from '@angular/router';

import { AuthService } from '../../core/services/auth';
import { UsuarioSesion } from '../../core/models/auth';
import { ProductoService } from '../../core/services/producto';
import { UsuarioService } from '../../core/services/usuario';
import Swal from 'sweetalert2';

interface NotificacionSistema {
  id: number;
  titulo: string;
  mensaje: string;
  tipo: 'warning' | 'danger';
  tiempo: string;
}

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.css'
})
export class AdminLayout implements OnInit {

  usuario: UsuarioSesion | null = null;
  sidebarColapsado: boolean = false;
  mostrarDropdownNotificaciones: boolean = false;
  notificaciones: NotificacionSistema[] = [];
  mostrarModalPerfil: boolean = false;
  mostrarClavePerfil: boolean = false;

  // ESTADO DE LOS MENÚS DESPLEGABLES DEL ADMIN
  catalogoAbierto: boolean = false;
  inventarioAbierto: boolean = false;
  reportesAbierto: boolean = false;

  // ESTADO DE LOS MENÚS DESPLEGABLES DEL VENDEDOR
  ventasGrupoAbierto: boolean = false;
  catalogoStockAbierto: boolean = false;
  rendimientoAbierto: boolean = false;

  perfilActual = {
    nombre: '',
    clave: ''
  };

  constructor(
    private authService: AuthService,
    private usuarioService: UsuarioService,
    private productoService: ProductoService,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {
    this.usuario = this.authService.obtenerSesion();
  }

  ngOnInit(): void {
    // Solo cargamos las alertas si el usuario no las ha marcado como leídas en esta sesión
    if (!sessionStorage.getItem('notificaciones_stock_leidas')) {
      this.cargarAlertasStock();
    }
  }

  calcularStockTotal(p: any): number {
    if (!p.tallas || !Array.isArray(p.tallas)) return 0;
    return p.tallas.reduce((acc: number, t: any) => acc + (t.stock || 0), 0);
  }

  cargarAlertasStock(): void {
    this.productoService.listar().subscribe({
      next: (productos) => {
        const alertas: NotificacionSistema[] = [];
        let idCounter = 1;

        productos.forEach(p => {
          if (p.estado) {
            const stockTotal = this.calcularStockTotal(p);

            if (stockTotal === 0) {
              alertas.push({
                id: idCounter++,
                titulo: 'Producto Agotado',
                mensaje: `El producto '${p.nombre}' se encuentra agotado (0 unidades).`,
                tipo: 'danger',
                tiempo: 'Ahora'
              });
            } else if (stockTotal > 0 && stockTotal <= 5) {
              alertas.push({
                id: idCounter++,
                titulo: 'Stock Bajo',
                mensaje: `Quedan solo ${stockTotal} unidades de '${p.nombre}'.`,
                tipo: 'warning',
                tiempo: 'Ahora'
              });
            }
          }
        });

        this.notificaciones = alertas;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar alertas dinámicas:', err);
      }
    });
  }

  toggleNotificaciones(): void {
    this.mostrarDropdownNotificaciones = !this.mostrarDropdownNotificaciones;
    this.cd.detectChanges();
  }

  cerrarNotificaciones(): void {
    this.mostrarDropdownNotificaciones = false;
    this.cd.detectChanges();
  }

  marcarComoLeidas(): void {
    this.notificaciones = [];
    this.mostrarDropdownNotificaciones = false;
    // Guardamos en la sesión del navegador para que no vuelvan a aparecer hasta cerrar sesión o navegador
    sessionStorage.setItem('notificaciones_stock_leidas', 'true');
    this.cd.detectChanges();
  }

  toggleSidebar(): void {
    this.sidebarColapsado = !this.sidebarColapsado;
    this.cd.detectChanges();
  }

  abrirPerfil(): void {
    if (!this.usuario) return;
    this.perfilActual = {
      nombre: this.usuario.nombre || '',
      clave: ''
    };
    this.mostrarClavePerfil = false;
    this.mostrarModalPerfil = true;
    this.cd.detectChanges();
  }

  cerrarPerfil(): void {
    this.mostrarModalPerfil = false;
    this.cd.detectChanges();
  }

  toggleMostrarClave(): void {
    this.mostrarClavePerfil = !this.mostrarClavePerfil;
    this.cd.detectChanges();
  }

  guardarPerfil(): void {
    if (!this.usuario || !this.usuario.id_usuario) {
      Swal.fire('Error', 'No se identificó la sesión actual.', 'error');
      return;
    }

    const nuevoNombre = this.perfilActual.nombre.trim();

    if (!nuevoNombre) {
      Swal.fire('Campo Requerido', 'Debes ingresar tu nombre.', 'warning');
      return;
    }

    if (/\d/.test(nuevoNombre)) {
      Swal.fire('Formato Inválido', 'El nombre no debe contener números.', 'warning');
      return;
    }

    const payload: any = {
      id_usuario: this.usuario.id_usuario,
      nombre: nuevoNombre,
      usuario: this.usuario.usuario,
      estado: true
    };

    if (this.perfilActual.clave.trim()) {
      payload.clave = this.perfilActual.clave.trim();
    }

    this.usuarioService.actualizar(this.usuario.id_usuario, payload).subscribe({
      next: () => {
        if (this.usuario) {
          this.usuario.nombre = nuevoNombre;
          localStorage.setItem('usuarioSesion', JSON.stringify(this.usuario));
        }

        this.cerrarPerfil();
        Swal.fire({
          icon: 'success',
          title: '¡Perfil Actualizado!',
          text: 'Tus datos fueron guardados correctamente.',
          timer: 2000,
          showConfirmButton: false
        });
      },
      error: (err) => {
        console.error('Error al actualizar perfil:', err);
        Swal.fire('Error', 'No se pudo actualizar tu perfil.', 'error');
      }
    });
  }

  get esAdmin(): boolean {
    return this.authService.esAdmin();
  }

  toggleGrupo(grupo: 'catalogo' | 'inventario' | 'reportes'): void {
    if (this.sidebarColapsado) {
      this.sidebarColapsado = false;
      this.catalogoAbierto = grupo === 'catalogo';
      this.inventarioAbierto = grupo === 'inventario';
      this.reportesAbierto = grupo === 'reportes';
      this.cd.detectChanges();
      return;
    }

    if (grupo === 'catalogo') {
      this.catalogoAbierto = !this.catalogoAbierto;
    } else if (grupo === 'inventario') {
      this.inventarioAbierto = !this.inventarioAbierto;
    } else {
      this.reportesAbierto = !this.reportesAbierto;
    }

    this.cd.detectChanges();
  }

  toggleGrupoVendedor(grupo: 'ventas' | 'catalogoStock' | 'rendimiento'): void {
    if (this.sidebarColapsado) {
      this.sidebarColapsado = false;
      this.ventasGrupoAbierto = grupo === 'ventas';
      this.catalogoStockAbierto = grupo === 'catalogoStock';
      this.rendimientoAbierto = grupo === 'rendimiento';
      this.cd.detectChanges();
      return;
    }

    if (grupo === 'ventas') {
      this.ventasGrupoAbierto = !this.ventasGrupoAbierto;
    } else if (grupo === 'catalogoStock') {
      this.catalogoStockAbierto = !this.catalogoStockAbierto;
    } else {
      this.rendimientoAbierto = !this.rendimientoAbierto;
    }

    this.cd.detectChanges();
  }

  get inicialUsuario(): string {
    if (!this.usuario || !this.usuario.nombre) return 'U';
    return this.usuario.nombre.charAt(0).toUpperCase();
  }

  cerrarSesion(): void {
    Swal.fire({
      title: '¿Cerrar Sesión?',
      text: '¿Estás seguro de que deseas salir del panel?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#2563eb',
      cancelButtonColor: '#64748b',
      confirmButtonText: 'Sí, salir',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        // Limpiamos la marca de las notificaciones al salir de sesión
        sessionStorage.removeItem('notificaciones_stock_leidas');
        this.authService.cerrarSesion();
        this.router.navigate(['/login']);
      }
    });
  }
}