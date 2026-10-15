export interface DashboardAdmin {
  ingresosDia: number;
  productosEnAlerta: number;
  productosActivos: number;
  clientesNuevos: number;
  cantidadVentas: number;
  ticketPromedio: number;

  ventasSemanales: any[];
  stockCategorias: any[];
  topVendedores: any[];
}