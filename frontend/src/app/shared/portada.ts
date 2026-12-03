import { Component, computed, input } from '@angular/core';
import { esArchivoDelApi } from '../core/api.service';

/** Imagen de portada del demo o un disco de vinilo si no tiene. */
@Component({
  selector: 'app-portada',
  template: `
    @if (src()) {
      <img class="portada" [src]="src()" [alt]="'Portada de ' + titulo()" loading="lazy" />
    } @else {
      <div class="portada portada-vacia"><span class="disco"></span></div>
    }
  `,
})
export class Portada {
  readonly url = input<string | null>();
  readonly titulo = input('');
  protected readonly src = computed(() => (esArchivoDelApi(this.url()) ? this.url() : null));
}
