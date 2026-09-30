import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-comisiones-ciclo',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './comisiones-ciclo.html',
  styleUrl: './comisiones-ciclo.css'
})
export class ComisionesCiclo implements OnInit {
  comisionAcumulada: number = 0;
  totalVentasCerradas: number = 0;
  totalVendido: number = 0;
  porcentajeMeta: number = 0;
  cargando: boolean = false;
  
  idVendedor: number = 1; 

  // Variables calculadas para los rangos dinámicos
  nivelActual: string = 'Bronce';
  faltanteOro: number = 0;

  constructor(
    private http: HttpClient, 
    private cd: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    const sesionGuardada = localStorage.getItem('usuarioSesion'); 
    if (sesionGuardada) {
      try {
        const datosUser = JSON.parse(sesionGuardada);
        this.idVendedor = datosUser.id_usuario || 1;
      } catch (e) {
        console.error('Error al parsear usuarioSesion:', e);
      }
    }

    this.consultarComisiones();
  }

  consultarComisiones(): void {
    this.cargando = true;
    
    this.http.get<any>(`http://localhost:8080/api/reportes/json/comision-ciclo/${this.idVendedor}`).subscribe({
      next: (data) => {
        this.comisionAcumulada = data.comisionAcumulada || 0;
        this.totalVentasCerradas = data.totalVentasCerradas || 0;
        this.totalVendido = data.totalVendido || 0;
        
        // Cálculo del porcentaje de la barra de progreso (Meta fija de S/. 5,000 por ciclo)
        const metaSugerida = 5000;
        this.porcentajeMeta = Math.min(Math.round((this.totalVendido / metaSugerida) * 100), 100);

        // Lógica automática para determinar el nivel actual y lo que falta
        this.calcularRangosDinamicos();

        this.cargando = false;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Error al cargar comisiones del ciclo:', err);
        this.cargando = false;
        this.cd.detectChanges();
      }
    });
  }

  calcularRangosDinamicos(): void {
    const ventas = this.totalVendido;
    const metaOro = 5000;

    if (ventas <= 2000) {
      this.nivelActual = 'Bronce';
    } else if (ventas > 2000 && ventas <= 5000) {
      this.nivelActual = 'Plata';
    } else {
      this.nivelActual = 'Oro';
    }

    // Cuánto falta para la meta de Oro (5000)
    this.faltanteOro = Math.max(metaOro - ventas, 0);
  }
}