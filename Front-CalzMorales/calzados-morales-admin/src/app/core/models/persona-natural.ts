import { Cliente } from './cliente';

export interface PersonaNatural
  extends Cliente {

  dni: string;

  nombre: string;

  apellido: string;

  genero: number | null;

}