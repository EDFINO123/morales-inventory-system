import { Categoria } from './categoria';
import { Color } from './color';
import { Material } from './material';
import { Talla } from './talla';


export interface Producto {

  id_producto?: number;

  nombre: string;

  descripcion?: string;

  precio: number;

  estado?: boolean;

  categoria: Categoria;

  color?: Color | null;

  material?: Material | null;

  imagenes?: ProductoImagen[];

  tallas?: ProductoTalla[];

}


export interface ProductoImagen {

  idImagen?: number;

  imagenUrl: string;

}


export interface ProductoTalla {

  id?: {
    id_producto?: number;
    id_talla?: number;
  };

  talla: Talla;

  stock: number;

}