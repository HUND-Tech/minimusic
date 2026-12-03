import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Catalogo, Demo, ESTADOS } from '../core/models';
import { SesionService } from '../core/sesion.service';
import { EstadoBadge } from '../shared/estado';
import { Portada } from '../shared/portada';

@Component({
  selector: 'app-demos',
  imports: [FormsModule, RouterLink, EstadoBadge, Portada],
  template: `
    <div class="encabezado">
      <div>
        <h1>{{ sesion.esArtista() ? 'Mis demos' : 'Demos recibidos' }}</h1>
        <span class="tenue">{{ demos().length }} demo(s)</span>
      </div>
      <div class="fila">
        <select [(ngModel)]="estado" (change)="cargar()" aria-label="Filtrar por estado">
          <option value="">Todos los estados</option>
          @for (e of estados; track e) { <option [value]="e">{{ e }}</option> }
        </select>
        <select [(ngModel)]="idGenero" (change)="cargar()" aria-label="Filtrar por genero">
          <option [ngValue]="undefined">Todos los generos</option>
          @for (g of generos(); track g.id) { <option [ngValue]="g.id">{{ g.nombre }}</option> }
        </select>
        <a class="btn" routerLink="/demos/nuevo">+ Subir demo</a>
      </div>
    </div>

    @if (cargando()) {
      <p class="cargando">Cargando demos...</p>
    } @else if (demos().length === 0) {
      <div class="tarjeta vacio">No hay demos con esos filtros.</div>
    } @else {
      <div class="demos">
        @for (d of demos(); track d.idDemo) {
          <a class="demo" [routerLink]="['/demos', d.idDemo]">
            <app-portada [url]="d.portadaLink" [titulo]="d.nombreDemo" />
            <div class="info">
              <span class="titulo">{{ d.nombreDemo }}</span>
              <span class="tenue">{{ d.artista }} · {{ d.genero }}</span>
              <div class="fila"><app-estado [valor]="d.estadoActual" /> <small>{{ d.anio }}</small></div>
            </div>
          </a>
        }
      </div>
    }
  `,
})
export class DemosPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);
  protected readonly sesion = inject(SesionService);

  protected readonly estados = ESTADOS;
  protected readonly demos = signal<Demo[]>([]);
  protected readonly generos = signal<Catalogo[]>([]);
  protected readonly cargando = signal(true);
  protected estado = '';
  protected idGenero?: number;

  ngOnInit(): void {
    this.api.catalogo('generos').subscribe((g) => this.generos.set(g));
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    // Un artista solo ve sus propios demos
    const idPersona = this.sesion.esArtista() ? this.sesion.sesion()!.idPersona : undefined;
    this.api.demos({ estado: this.estado, idGenero: this.idGenero, idPersona }).subscribe({
      next: (d) => {
        this.demos.set(d);
        this.cargando.set(false);
      },
      error: (e) => {
        this.avisos.errorHttp(e);
        this.cargando.set(false);
      },
    });
  }
}
