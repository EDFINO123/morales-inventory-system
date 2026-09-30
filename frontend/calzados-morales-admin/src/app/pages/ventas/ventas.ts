import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  OnInit,
  ViewChild
} from '@angular/core';

import {
  CommonModule
} from '@angular/common';

import {
  FormsModule
} from '@angular/forms';

import {
  Producto,
  ProductoTalla
} from '../../core/models/producto';

import {
  VentaRequest,
  VentaRespuesta
} from '../../core/models/venta';

import {
  ProductoService
} from '../../core/services/producto';

import {
  PersonaNaturalService
} from '../../core/services/persona-natural';

import {
  PersonaJuridicaService
} from '../../core/services/persona-juridica';

import {
  VentaService
} from '../../core/services/venta';

import {
  AuthService
} from '../../core/services/auth';

import Swal from 'sweetalert2';


interface ClienteVenta {
  id_cliente: number;
  nombre: string;
  documento: string;
  tipo: string;
}


interface ItemCarrito {
  id_producto: number;
  id_talla: number;
  productoNombre: string;
  tallaNombre: string;
  cantidad: number;
  precio: number;
  subtotal: number;
  stockDisponible: number;
}


@Component({
  selector: 'app-ventas',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './ventas.html',
  styleUrl: './ventas.css'
})
export class Ventas implements OnInit {

  @ViewChild('inputBusqueda') inputBusqueda?: ElementRef<HTMLInputElement>;
  @ViewChild('inputBusquedaCliente') inputBusquedaCliente?: ElementRef<HTMLInputElement>;

  productos: Producto[] = [];
  carrito: ItemCarrito[] = [];

  idClienteSeleccionado: number | null = null;
  idProductoSeleccionado: number | null = null;
  idTallaSeleccionada: number | null = null;

  cantidad = 1;
  tipoComprobante: string | null = null;
  metodoPago: string | null = null;

  productoSeleccionado: Producto | null = null;
  tallasDisponibles: ProductoTalla[] = [];
  stockDisponible: number = 0;
  total = 0;

  cargando = false;
  registrando = false;

  mensaje = '';
  tipoMensaje: 'success' | 'danger' | 'info' = 'info';
  ultimaVenta: VentaRespuesta | null = null;

  // Propiedades para productos
  textoBusquedaProducto: string = '';
  mostrarSugerenciasProductos: boolean = false;

  // Propiedades para clientes (Solo activos)
  textoBusquedaCliente: string = '';
  mostrarSugerenciasClientes: boolean = false;
  clientesNaturalesCache: ClienteVenta[] = [];
  clientesJuridicosCache: ClienteVenta[] = [];
  clientesFiltradosBusqueda: ClienteVenta[] = [];

  constructor(
    private productoService: ProductoService,
    private naturalService: PersonaNaturalService,
    private juridicaService: PersonaJuridicaService,
    private ventaService: VentaService,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) {}


  ngOnInit(): void {
    this.cargarDatos();
  }


 cargarDatos(): void {
    this.cargando = true;
    this.cd.detectChanges();

    this.productoService.listar().subscribe({
      next: (respuestaProductos) => {
        this.productos = respuestaProductos.filter(producto => producto.estado);
        
        // Precargamos las personas naturales FILTRANDO SOLO LAS ACTIVAS
        this.naturalService.listar().subscribe({
          next: (naturales) => {
            this.clientesNaturalesCache = (naturales || [])
              .filter(c => c.estado === true) // 🛑 Validación estricta y limpia de activo
              .map(c => ({
                id_cliente: c.id_cliente!,
                nombre: `${c.nombre || ''} ${c.apellido || ''}`.trim(),
                documento: c.dni || '',
                tipo: 'Natural'
              }));
            this.cd.detectChanges();
          },
          error: (err) => console.error('Error cargando naturales:', err)
        });

        // Precargamos las personas jurídicas FILTRANDO SOLO LAS ACTIVAS
        this.juridicaService.listar().subscribe({
          next: (juridicas) => {
            this.clientesJuridicosCache = (juridicas || [])
              .filter(c => c.estado === true) // 🛑 Validación estricta y limpia de activo
              .map(c => ({
                id_cliente: c.id_cliente!,
                nombre: c.razonSocial || '',
                documento: c.ruc || '',
                tipo: 'Jurídica'
              }));
            this.cd.detectChanges();
          },
          error: (err) => console.error('Error cargando jurídicas:', err)
        });

        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (error: any) => {
        console.error('Error cargando datos:', error);
        this.cargando = false;
        this.mostrarMensaje('No se pudieron cargar los datos necesarios para la venta.', 'danger');
      }
    });
  }

  // Búsqueda instantánea en memoria solo entre clientes activos
  onSearchClienteChange(valor: string): void {
    this.textoBusquedaCliente = valor;
    this.mostrarSugerenciasClientes = true;

    if (!valor || valor.trim() === '') {
      this.clientesFiltradosBusqueda = [];
      this.idClienteSeleccionado = null;
      this.cd.detectChanges();
      return;
    }

    const termino = valor.toLowerCase().trim();
    const todosClientes = [...this.clientesNaturalesCache, ...this.clientesJuridicosCache];

    this.clientesFiltradosBusqueda = todosClientes.filter(c => 
      c.nombre.toLowerCase().includes(termino) || 
      c.documento.toLowerCase().includes(termino)
    );

    this.cd.detectChanges();
  }


  seleccionarClienteDesdeSugerencia(cliente: ClienteVenta): void {
    this.idClienteSeleccionado = cliente.id_cliente;
    this.textoBusquedaCliente = `${cliente.nombre} - ${cliente.documento} (${cliente.tipo})`;
    this.mostrarSugerenciasClientes = false;
    this.cd.detectChanges();
  }


  onSearchChange(valor: string): void {
    this.textoBusquedaProducto = valor;
    this.mostrarSugerenciasProductos = true;
    this.cd.detectChanges();
  }


  get productosFiltradosBusqueda(): Producto[] {
    const termino = this.textoBusquedaProducto.toLowerCase().trim();
    if (!termino) return [];

    if (this.productoSeleccionado && this.productoSeleccionado.nombre.toLowerCase() === termino) {
      return [];
    }
    
    return this.productos.filter(p => 
      p.nombre.toLowerCase().includes(termino) ||
      (p.categoria?.nombre && p.categoria.nombre.toLowerCase().includes(termino))
    );
  }


  seleccionarProductoDesdeSugerencia(prod: Producto): void {
    this.idProductoSeleccionado = prod.id_producto!;
    this.textoBusquedaProducto = prod.nombre;
    this.mostrarSugerenciasProductos = false;
    this.cambiarProducto();
  }


  cambiarProducto(): void {
    this.idTallaSeleccionada = null;
    this.stockDisponible = 0;
    this.tallasDisponibles = [];

    if (this.idProductoSeleccionado === null) {
      this.productoSeleccionado = null;
      this.cd.detectChanges();
      return;
    }

    this.productoSeleccionado = this.productos.find(
      producto => producto.id_producto === this.idProductoSeleccionado
    ) ?? null;

    if (this.productoSeleccionado) {
      this.tallasDisponibles = this.productoSeleccionado.tallas
        ?.filter(productoTalla => productoTalla.talla.estado)
        ?? [];
    }

    this.cd.detectChanges();
  }


  cambiarTalla(): void {
    this.stockDisponible = 0;

    if (this.idTallaSeleccionada === null) {
      this.cd.detectChanges();
      return;
    }

    const productoTalla = this.tallasDisponibles.find(
      pt => pt.talla.id_talla === this.idTallaSeleccionada
    );

    if (productoTalla) {
      this.stockDisponible = productoTalla.stock ?? 0;
    }

    this.cd.detectChanges();
  }


  agregarProducto(): void {
    if (this.idProductoSeleccionado === null) {
      this.mostrarMensaje('Seleccione un producto.', 'danger');
      return;
    }

    if (this.idTallaSeleccionada === null) {
      this.mostrarMensaje('Seleccione una talla.', 'danger');
      return;
    }

    if (!this.productoSeleccionado) {
      this.mostrarMensaje('Producto inválido.', 'danger');
      return;
    }

    if (this.cantidad <= 0) {
      this.mostrarMensaje('La cantidad debe ser mayor a cero.', 'danger');
      return;
    }

    const productoTalla = this.tallasDisponibles.find(
      pt => pt.talla.id_talla === this.idTallaSeleccionada
    );

    if (!productoTalla) {
      this.mostrarMensaje('La talla seleccionada no es válida.', 'danger');
      return;
    }

    if (productoTalla.stock <= 0) {
      this.mostrarMensaje('Lo sentimos, esta talla se encuentra agotada (Stock 0).', 'danger');
      return;
    }

    const existente = this.carrito.find(
      item => item.id_producto === this.idProductoSeleccionado && item.id_talla === this.idTallaSeleccionada
    );

    if (existente) {
      const nuevaCantidad = existente.cantidad + this.cantidad;

      if (nuevaCantidad > productoTalla.stock) {
        this.mostrarMensaje(`No puedes superar el stock disponible (${productoTalla.stock}).`, 'danger');
        return;
      }

      existente.cantidad = nuevaCantidad;
      existente.subtotal = existente.cantidad * existente.precio;

    } else {
      if (this.cantidad > productoTalla.stock) {
        this.mostrarMensaje(`Stock insuficiente. Disponible: ${productoTalla.stock}.`, 'danger');
        return;
      }

      this.carrito.push({
        id_producto: this.productoSeleccionado.id_producto!,
        id_talla: productoTalla.talla.id_talla!,
        productoNombre: this.productoSeleccionado.nombre,
        tallaNombre: productoTalla.talla.nombre,
        cantidad: this.cantidad,
        precio: Number(this.productoSeleccionado.precio),
        subtotal: Number(this.productoSeleccionado.precio) * this.cantidad,
        stockDisponible: productoTalla.stock
      });
    }

    this.calcularTotal();

    this.cantidad = 1;
    this.idTallaSeleccionada = null;
    this.stockDisponible = 0;
    this.idProductoSeleccionado = null;
    this.textoBusquedaProducto = '';
    this.productoSeleccionado = null;
    this.tallasDisponibles = [];

    this.mostrarMensaje('Producto agregado a la venta.', 'success');
    this.cd.detectChanges();

    setTimeout(() => {
      if (this.inputBusqueda && this.inputBusqueda.nativeElement) {
        this.inputBusqueda.nativeElement.focus();
      }
    }, 100);
  }


  quitarProducto(index: number): void {
    this.carrito.splice(index, 1);
    this.calcularTotal();
    this.cd.detectChanges();
  }


  limpiarCarrito(): void {
    if (this.carrito.length === 0) return;

    Swal.fire({
      title: '¿Limpiar carrito?',
      text: '¿Deseas quitar todos los productos de la venta actual?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#ef4444',
      cancelButtonColor: '#64748b',
      confirmButtonText: 'Sí, limpiar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this.carrito = [];
        this.calcularTotal();
        this.cd.detectChanges();
      }
    });
  }


  calcularTotal(): void {
    this.total = this.carrito.reduce(
      (acumulado, item) => acumulado + item.subtotal,
      0
    );
  }


  registrarVenta(): void {
    if (this.idClienteSeleccionado === null) {
      this.mostrarMensaje('Seleccione un cliente.', 'danger');
      return;
    }

    if (!this.tipoComprobante) {
      this.mostrarMensaje('Seleccione el tipo de comprobante.', 'danger');
      return;
    }

    if (!this.metodoPago) {
      this.mostrarMensaje('Seleccione el método de pago.', 'danger');
      return;
    }

    if (this.carrito.length === 0) {
      this.mostrarMensaje('Debe agregar al menos un producto.', 'danger');
      return;
    }

    const sesion = this.authService.obtenerSesion();

    if (!sesion) {
      this.mostrarMensaje('No se encontró la sesión del usuario.', 'danger');
      return;
    }

    const venta: VentaRequest = {
      id_cliente: this.idClienteSeleccionado,
      id_usuario: sesion.id_usuario,
      tipo_comprobante: this.tipoComprobante,
      metodo_pago: this.metodoPago,
      detalles: this.carrito.map(item => ({
        id_producto: item.id_producto,
        id_talla: item.id_talla,
        cantidad: item.cantidad,
        precio: item.precio
      }))
    };

    this.registrando = true;
    this.cd.detectChanges();

    this.ventaService.registrar(venta).subscribe({
      next: (respuesta) => {
        this.ultimaVenta = respuesta;
        this.registrando = false;
        this.carrito = [];
        this.total = 0;
        this.idProductoSeleccionado = null;
        this.idTallaSeleccionada = null;
        this.productoSeleccionado = null;
        this.tallasDisponibles = [];
        this.stockDisponible = 0;
        this.textoBusquedaProducto = '';
        this.textoBusquedaCliente = '';
        this.idClienteSeleccionado = null;
        this.tipoComprobante = null;
        this.metodoPago = null;

        this.cargarDatos();

        Swal.fire({
          icon: 'success',
          title: '¡Venta registrada con éxito!',
          html: `Comprobante: <b>${respuesta.numero_comprobante}</b><br>Total: <b class="text-success">S/ ${Number(respuesta.total).toFixed(2)}</b>`,
          showCancelButton: true,
          confirmButtonText: 'Aceptar',
          confirmButtonColor: '#15803d',
          cancelButtonText: '<i class="bi bi-file-earmark-pdf"></i> Descargar PDF',
          cancelButtonColor: '#0284c7'
        }).then((result) => {
          if (result.dismiss === Swal.DismissReason.cancel && respuesta.id_venta) {
            this.descargarPdf(respuesta.id_venta);
          }
        });

        this.cd.detectChanges();
      },
      error: (error: any) => {
        console.error('Error registrando venta:', error);
        this.registrando = false;
        this.mostrarMensaje(
          error.error?.error || 'No se pudo registrar la venta.',
          'danger'
        );
        this.cd.detectChanges();
      }
    });
  }


  descargarPdf(idVenta: number): void {
    this.ventaService.descargarComprobantePdf(idVenta).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `comprobante_${idVenta}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error('Error al descargar PDF:', err);
        this.mostrarMensaje('No se pudo descargar el comprobante en PDF.', 'danger');
      }
    });
  }


  mostrarMensaje(
    texto: string,
    tipo: 'success' | 'danger' | 'info'
  ): void {
    const iconoSwal = tipo === 'danger' ? 'error' : (tipo === 'success' ? 'success' : 'info');

    const Toast = Swal.mixin({
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: 3000,
      timerProgressBar: true,
      didOpen: (toast) => {
        toast.onmouseenter = Swal.stopTimer;
        toast.onmouseleave = Swal.resumeTimer;
      }
    });

    Toast.fire({
      icon: iconoSwal,
      title: texto
    });

    this.cd.detectChanges();
  }

}