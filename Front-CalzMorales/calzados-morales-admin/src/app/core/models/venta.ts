export interface DetalleVentaRequest {

  id_producto: number;

  id_talla: number;

  cantidad: number;

  precio: number;

}


export interface VentaRequest {

  id_cliente: number;

  id_usuario: number;

  tipo_comprobante: string;

  metodo_pago: string;

  detalles: DetalleVentaRequest[];

}


export interface VentaRespuesta {

  id_venta: number;

  numero_comprobante: string;

  total: number;

}


export interface VentaListado {

  id_venta: number;

  cliente_nombre: string;

  monto_total: number;

  fecha: string;

  numero_comprobante: string;

  estado: string;

}