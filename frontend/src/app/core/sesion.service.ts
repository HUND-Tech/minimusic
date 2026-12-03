import { Injectable, computed, signal } from '@angular/core';
import { Sesion } from './models';

const CLAVE = 'minimusic.sesion';

/**
 * Guarda la persona que inicio sesion (en sessionStorage, se borra al cerrar la pestana)
 * y expone su rol para mostrar u ocultar opciones.
 */
@Injectable({ providedIn: 'root' })
export class SesionService {
  private readonly actual = signal<Sesion | null>(leer());

  readonly sesion = this.actual.asReadonly();
  readonly iniciada = computed(() => this.actual() !== null);
  readonly esArtista = computed(() => this.actual()?.rol === 'Artista');
  /** Evaluadores A&R y administradores pueden evaluar demos y administrar catalogos. */
  readonly esPersonal = computed(() => !!this.actual() && this.actual()!.rol !== 'Artista');
  readonly esAdmin = computed(() => this.actual()?.rol === 'Administrador');

  iniciar(s: Sesion): void {
    sessionStorage.setItem(CLAVE, JSON.stringify(s));
    this.actual.set(s);
  }

  cerrar(): void {
    sessionStorage.removeItem(CLAVE);
    this.actual.set(null);
  }
}

function leer(): Sesion | null {
  try {
    const s = sessionStorage.getItem(CLAVE);
    return s ? (JSON.parse(s) as Sesion) : null;
  } catch {
    return null;
  }
}
