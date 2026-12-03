import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Autorizacion, Catalogo, Contrato, Demo, Direccion, LogEstado, Persona, PersonaRequest,
  ReporteGlobal, RespuestaCorreo, Sesion,
} from './models';

/** Tipos de catalogo que expone el API. */
export type TipoCatalogo = 'generos' | 'roles' | 'estados';

/**
 * Acceso al API REST. Las rutas son relativas (/api/...): en desarrollo las reenvia el proxy de
 * ng serve y en produccion el frontend se sirve desde el mismo servidor que el API.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // ---------- Acceso ----------
  login(usuario: string, password: string): Observable<Sesion> {
    return this.http.post<Sesion>('/api/auth/login', { usuario, password });
  }

  // ---------- Catalogos ----------
  catalogo(tipo: TipoCatalogo): Observable<Catalogo[]> {
    return this.http.get<Catalogo[]>(`/api/${tipo}`);
  }
  crearCatalogo(tipo: TipoCatalogo, nombre: string): Observable<Catalogo> {
    return this.http.post<Catalogo>(`/api/${tipo}`, { nombre });
  }
  actualizarCatalogo(tipo: TipoCatalogo, id: number, nombre: string): Observable<Catalogo> {
    return this.http.put<Catalogo>(`/api/${tipo}/${id}`, { nombre });
  }
  eliminarCatalogo(tipo: TipoCatalogo, id: number): Observable<void> {
    return this.http.delete<void>(`/api/${tipo}/${id}`);
  }

  // ---------- Personas ----------
  personas(idRol?: number): Observable<Persona[]> {
    const params = idRol ? new HttpParams().set('idRol', idRol) : undefined;
    return this.http.get<Persona[]>('/api/personas', { params });
  }
  crearPersona(p: PersonaRequest): Observable<Persona> {
    return this.http.post<Persona>('/api/personas', p);
  }
  actualizarPersona(id: number, p: PersonaRequest): Observable<Persona> {
    return this.http.put<Persona>(`/api/personas/${id}`, p);
  }
  eliminarPersona(id: number): Observable<void> {
    return this.http.delete<void>(`/api/personas/${id}`);
  }
  crearCuenta(usuario: string, password: string, idPersona: number): Observable<unknown> {
    return this.http.post('/api/logins', { usuario, password, idPersona });
  }

  // ---------- Demos ----------
  demos(filtros: { estado?: string; idGenero?: number; idPersona?: number } = {}): Observable<Demo[]> {
    let params = new HttpParams();
    for (const [k, v] of Object.entries(filtros)) {
      if (v !== undefined && v !== null && v !== '') params = params.set(k, String(v));
    }
    return this.http.get<Demo[]>('/api/demos', { params });
  }
  demo(id: number): Observable<Demo> {
    return this.http.get<Demo>(`/api/demos/${id}`);
  }
  /** Alta con multipart: campos de texto + audio .mp3 + portada opcional. */
  subirDemo(datos: FormData): Observable<Demo> {
    return this.http.post<Demo>('/api/demos/subir', datos);
  }
  actualizarDemo(id: number, d: Partial<Demo>): Observable<Demo> {
    return this.http.put<Demo>(`/api/demos/${id}`, d);
  }
  cambiarAudio(id: number, audio: File): Observable<Demo> {
    const f = new FormData();
    f.append('audio', audio);
    return this.http.post<Demo>(`/api/demos/${id}/audio`, f);
  }
  cambiarPortada(id: number, portada: File): Observable<Demo> {
    const f = new FormData();
    f.append('portada', portada);
    return this.http.post<Demo>(`/api/demos/${id}/portada`, f);
  }
  eliminarDemo(id: number): Observable<void> {
    return this.http.delete<void>(`/api/demos/${id}`);
  }

  // ---------- Bitacora ----------
  historial(idDemo: number): Observable<LogEstado[]> {
    return this.http.get<LogEstado[]>('/api/logs-estado', { params: { idDemo } });
  }
  cambiarEstado(idDemo: number, idPersona: number, idEstado: number, observaciones: string): Observable<LogEstado> {
    return this.http.post<LogEstado>('/api/logs-estado', { idDemo, idPersona, idEstado, observaciones });
  }

  // ---------- Contratos y autorizaciones ----------
  contratoDeDemo(idDemo: number): Observable<Contrato> {
    return this.http.get<Contrato>(`/api/contratos/demo/${idDemo}`);
  }
  subirContratoFirmado(idContrato: number, pdf: File): Observable<Contrato> {
    const f = new FormData();
    f.append('archivo', pdf);
    return this.http.post<Contrato>(`/api/contratos/${idContrato}/firmado`, f);
  }
  autorizacionDeDemo(idDemo: number): Observable<Autorizacion> {
    return this.http.get<Autorizacion>(`/api/autorizaciones/demo/${idDemo}`);
  }
  autorizar(idDemo: number, idPersona: number, autorizado: boolean): Observable<Autorizacion> {
    return this.http.post<Autorizacion>('/api/autorizaciones', { idDemo, idPersona, autorizado });
  }

  // ---------- Reportes ----------
  reporteGlobal(): Observable<ReporteGlobal> {
    return this.http.get<ReporteGlobal>('/api/reportes/global');
  }
  reportePdf(estado?: string): Observable<Blob> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get('/api/reportes/demos/pdf', { params, responseType: 'blob' });
  }

  // ---------- Correo ----------
  enviarCorreo(datos: FormData): Observable<RespuestaCorreo> {
    return this.http.post<RespuestaCorreo>('/api/correos/enviar', datos);
  }
  reenviarNotificacion(idDemo: number): Observable<RespuestaCorreo> {
    return this.http.post<RespuestaCorreo>(`/api/correos/demos/${idDemo}/notificar`, {});
  }
}

/** Una ruta guardada por el API (/api/archivos/{id}) se puede reproducir; las simbolicas del script SQL no. */
export function esArchivoDelApi(url: string | null | undefined): url is string {
  return !!url && /^\/api\/archivos\/\d+$/.test(url);
}
