import { Routes } from '@angular/router';

import { AdminLayout } from './layout/admin-layout/admin-layout';
import { Dashboard } from './pages/dashboard/dashboard';
import { Categorias } from './pages/categorias/categorias';
import { Colores } from './pages/colores/colores';
import { Tallas } from './pages/tallas/tallas';
import { Materiales } from './pages/materiales/materiales';
import { Productos } from './pages/productos/productos';
import { Login } from './pages/login/login';
import { Usuarios } from './pages/usuarios/usuarios';
import { Clientes } from './pages/clientes/clientes';
import { Ventas } from './pages/ventas/ventas';


import { Reportes } from './pages/reportes/reportes'; 
import { StockReporte } from './pages/stock-reporte/stock-reporte'; 
import { VendedoresReporte } from './pages/vendedores-reporte/vendedores-reporte'; 
import { ClientesFrecuentesReporte } from './pages/clientes-frecuentes-reporte/clientes-frecuentes-reporte';
import { RotacionReporte } from './pages/rotacion-reporte/rotacion-reporte';


import { MisVentas } from './pages/mis-ventas/mis-ventas'; 
import { StockMultiTalla } from './pages/stock-multitalla/stock-multitalla'; 
import { ComisionesCiclo } from './pages/comisiones-ciclo/comisiones-ciclo'; 
import { MisClientes } from './pages/mis-clientes/mis-clientes'; 
import { MiHistorialComprobantes } from './pages/mi-historial-comprobantes/mi-historial-comprobantes'; // 5to Reporte: Historial de Comprobantes
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

const SOLO_ADMIN = roleGuard(['ADMINISTRADOR']);
const SOLO_VENDEDOR = roleGuard(['VENDEDOR']);

export const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: 'admin',
    component: AdminLayout,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: Dashboard
      },
      {
        path: 'usuarios',
        component: Usuarios,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'clientes',
        component: Clientes
      },
      {
        path: 'categorias',
        component: Categorias,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'productos',
        component: Productos
      },
      {
        path: 'colores',
        component: Colores,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'tallas',
        component: Tallas,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'materiales',
        component: Materiales,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'ventas',
        component: Ventas,
        canActivate: [SOLO_VENDEDOR]
      },

      
      {
        path: 'reporte-ventas-fechas',
        component: Reportes,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'stock-critico',
        component: StockReporte,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'reporte-vendedores',
        component: VendedoresReporte,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'reporte-clientes-frecuentes',
        component: ClientesFrecuentesReporte,
        canActivate: [SOLO_ADMIN]
      },
      {
        path: 'reporte-rotacion',
        component: RotacionReporte,
        canActivate: [SOLO_ADMIN]
      },

     
      {
        path: 'mi-resumen-ventas',
        component: MisVentas 
      },
      {
        path: 'mi-stock-multitalla',
        component: StockMultiTalla 
      },
      {
        path: 'comisiones-ciclo',
        component: ComisionesCiclo 
      },
      {
        path: 'mis-clientes-registrados',
        component: MisClientes 
      },
      {
        path: 'mi-historial-comprobantes',
        component: MiHistorialComprobantes 
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'admin/dashboard'
  }
];