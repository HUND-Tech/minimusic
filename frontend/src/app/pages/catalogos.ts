import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, TipoCatalogo } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Catalogo } from '../core/models';

interface Bloque {
  tipo: TipoCatalogo;
  titulo: string;
  items: Catalogo[];
  nuevo: string;
}

@Component({
  selector: 'app-catalogos',
  imports: [FormsModule],
  styles: `
    .cols { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 1rem; }
    ul { list-style: none; padding: 0; margin: 0 0 1rem; display: grid; gap: .4rem; }
    li { display: flex; gap: .4rem; align-items: center; }
  `,
  template: `
    <div class="encabezado"><h1>Catalogos</h1></div>
    <p class="tenue">Los estados "Pendiente", "En revision", "Aprobado" y "Rechazado" los usa la logica de evaluacion: no los renombres.</p>
    <div class="cols">
      @for (b of bloques(); track b.tipo) {
        <section class="tarjeta">
          <h2>{{ b.titulo }}</h2>
          <ul>
            @for (c of b.items; track c.id) {
              <li>
                <input [(ngModel)]="c.nombre" [attr.aria-label]="'Nombre de ' + c.nombre" />
                <button class="btn secundario chico" (click)="renombrar(b, c)">Guardar</button>
                <button class="btn peligro chico" (click)="eliminar(b, c)" aria-label="Eliminar">✕</button>
              </li>
            }
          </ul>
          <form class="fila" (ngSubmit)="crear(b)">
            <input [(ngModel)]="b.nuevo" name="nuevo" placeholder="Nuevo..." style="flex:1" />
            <button class="btn chico" type="submit" [disabled]="!b.nuevo.trim()">Agregar</button>
          </form>
        </section>
      }
    </div>
  `,
})
export class CatalogosPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);

  protected readonly bloques = signal<Bloque[]>([
    { tipo: 'generos', titulo: 'Generos musicales', items: [], nuevo: '' },
    { tipo: 'roles', titulo: 'Roles', items: [], nuevo: '' },
    { tipo: 'estados', titulo: 'Estados de un demo', items: [], nuevo: '' },
  ]);

  ngOnInit(): void {
    for (const b of this.bloques()) this.cargar(b);
  }

  cargar(b: Bloque): void {
    this.api.catalogo(b.tipo).subscribe((items) => {
      b.items = items;
      this.bloques.update((l) => [...l]);
    });
  }

  crear(b: Bloque): void {
    this.api.crearCatalogo(b.tipo, b.nuevo.trim()).subscribe(this.tras(b, 'Agregado'));
    b.nuevo = '';
  }

  renombrar(b: Bloque, c: Catalogo): void {
    this.api.actualizarCatalogo(b.tipo, c.id, c.nombre).subscribe(this.tras(b, 'Guardado'));
  }

  eliminar(b: Bloque, c: Catalogo): void {
    if (confirm(`¿Eliminar "${c.nombre}"?`)) this.api.eliminarCatalogo(b.tipo, c.id).subscribe(this.tras(b, 'Eliminado'));
  }

  private tras(b: Bloque, mensaje: string) {
    return {
      next: () => {
        this.avisos.ok(mensaje);
        this.cargar(b);
      },
      error: (e: unknown) => {
        this.avisos.errorHttp(e);
        this.cargar(b);
      },
    };
  }
}
