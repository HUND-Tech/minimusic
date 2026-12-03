import { Component, input } from '@angular/core';

/** Etiqueta de color con el estado de un demo. */
@Component({
  selector: 'app-estado',
  template: `<span class="estado {{ valor() ?? '' }}">{{ valor() ?? 'Sin estado' }}</span>`,
})
export class EstadoBadge {
  readonly valor = input<string | null>();
}
