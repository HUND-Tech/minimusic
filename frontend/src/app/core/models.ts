// Modelos que corresponden a los DTO del API de Spring Boot.

export interface Catalogo {
  id: number;
  nombre: string;
}

export interface Direccion {
  idDir?: number;
  lineaDireccion1: string;
  lineaDireccion2?: string | null;
  codigoPostal: string;
  ciudadLocalidad: string;
  codigoPaisIso: string;
  referencias?: string | null;
}

export interface Persona {
  idPersona: number;
  nombre: string;
  apellidoP: string;
  apellidoM: string | null;
  nombreArts: string | null;
  email: string;
  telefono: string | null;
  telCode: string | null;
  idRol: number;
  rol: string;
  direccion: Direccion | null;
}

export interface PersonaRequest {
  nombre: string;
  apellidoP: string;
  apellidoM?: string | null;
  nombreArts?: string | null;
  email: string;
  telefono?: string | null;
  telCode?: string | null;
  idRol: number;
  direccion?: Direccion | null;
}

export interface Sesion {
  idPersona: number;
  usuario: string;
  nombre: string;
  email: string;
  idRol: number;
  rol: string;
}

export interface Demo {
  idDemo: number;
  nombreDemo: string;
  album: string | null;
  nPista: number | null;
  nDisco: number | null;
  anio: number;
  fechaSubida: string;
  bpm: number | null;
  dirLink: string;
  portadaLink: string | null;
  compartir: boolean;
  idGenero: number;
  genero: string;
  idPersona: number;
  artista: string;
  estadoActual: string | null;
  ultimaActualizacion: string | null;
}

export interface LogEstado {
  idLog: number;
  fechaCambio: string;
  observaciones: string | null;
  idDemo: number;
  demo: string;
  idPersona: number;
  responsable: string;
  idEstado: number;
  estado: string;
}

export interface Contrato {
  idContrato: number;
  urlContratoG: string;
  urlContratoF: string | null;
  idDemo: number;
  demo: string;
  artista: string;
  firmado: boolean;
}

export interface Autorizacion {
  idArtistAppr: number;
  fechaAutoriz: string;
  autorizado: boolean;
  idDemo: number;
  demo: string;
  idPersona: number;
  artista: string;
}

export interface ResumenEstado {
  estado: string;
  total: number;
  porcentaje: number;
}

export interface ReporteGlobal {
  totalDemos: number;
  totalArtistas: number;
  porEstado: ResumenEstado[];
  generado: string;
}

export interface RespuestaCorreo {
  mensaje: string;
  destinatario: string;
  asunto: string;
  adjunto: string | null;
  fechaEnvio: string;
}

/** Cuerpo de error que devuelve el API. */
export interface ErrorApi {
  status: number;
  error: string;
  mensaje: string;
  detalles: string[] | null;
}

export const ESTADOS = ['Pendiente', 'En revision', 'Aprobado', 'Rechazado'] as const;
