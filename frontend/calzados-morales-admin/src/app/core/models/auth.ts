export interface LoginRequest {

  usuario: string;

  clave: string;

}


export interface UsuarioSesion {

  id_usuario: number;

  nombre: string;

  usuario: string;

  rol: string;

  token?: string;

}