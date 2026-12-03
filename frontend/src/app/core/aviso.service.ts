import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { ErrorApi } from './models';

export interface Aviso {
  id: number;
  tipo: 'ok' | 'error';
  texto: string;
}

/** Mensajes emergentes (exito o error) que se muestran unos segundos en la esquina. */
@Injectable({ providedIn: 'root' })
export class AvisoService {
  private siguiente = 1;
  readonly avisos = signal<Aviso[]>([]);

  ok(texto: string): void {
    this.mostrar('ok', texto);
  }

  error(texto: string): void {
    this.mostrar('error', texto);
  }

  /** Muestra el mensaje de error que devolvio el API (ErrorDTO) o uno generico. */
  errorHttp(e: unknown): void {
    this.error(mensajeDeError(e));
  }

  quitar(id: number): void {
    this.avisos.update((l) => l.filter((a) => a.id !== id));
  }

  private mostrar(tipo: Aviso['tipo'], texto: string): void {
    const id = this.siguiente++;
    this.avisos.update((l) => [...l, { id, tipo, texto }]);
    setTimeout(() => this.quitar(id), tipo === 'error' ? 7000 : 4000);
  }
}

export function mensajeDeError(e: unknown): string {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) return 'No hay conexion con el servidor';
    const cuerpo = e.error as Partial<ErrorApi> | null;
    if (cuerpo && typeof cuerpo === 'object' && cuerpo.mensaje) {
      return cuerpo.detalles?.length && e.status === 400
        ? `${cuerpo.mensaje}: ${cuerpo.detalles.join('; ')}`
        : cuerpo.mensaje;
    }
    return `Error ${e.status}`;
  }
  return 'Ocurrio un error inesperado';
}
