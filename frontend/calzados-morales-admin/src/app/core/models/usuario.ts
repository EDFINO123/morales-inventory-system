import { Rol } from './rol';

export interface Usuario {

  id_usuario?: number;

  nombre: string;

  usuario: string;

  clave?: string;

  estado?: boolean;

  rol: Rol | null;

}