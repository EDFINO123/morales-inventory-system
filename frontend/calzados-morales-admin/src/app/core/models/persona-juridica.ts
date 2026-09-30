import { Cliente } from './cliente';

export interface PersonaJuridica
  extends Cliente {

  ruc: string;

  razonSocial: string;

  repreLegal: string;

}