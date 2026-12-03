import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Demo, ESTADOS, ReporteGlobal } from '../core/models';
import { EstadoBadge } from '../shared/estado';

const COLORES: Record<string, string> = {
  Pendiente: '#f59e0b',
  'En revision': '#3b82f6',
  Aprobado: '#10b981',
  Rechazado: '#ef4444',
};

@Component({
  selector: 'app-reportes',
  imports: [FormsModule, RouterLink, DatePipe, EstadoBadge],
  styles: `
    .kpis { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 1rem; margin-bottom: 1rem; }
    .kpi .valor { font-size: 2rem; font-weight: 800; }
    .kpi .barra-color { height: 4px; border-radius: 2px; margin-bottom: .6rem; }
    .apilada { display: flex; height: 14px; border-radius: 7px; overflow: hidden; background: var(--panel-2); margin: .5rem 0 1rem; }
  `,
  template: `
    <div class="encabezado">
      <div>
        <h1>Reporte global de demos</h1>
        @if (global(); as g) { <span class="tenue">Actualizado {{ g.generado | date: 'dd/MM/yyyy HH:mm' }}</span> }
      </div>
      <div class="fila">
        <select [(ngModel)]="estado" (change)="cargarDemos()" aria-label="Filtrar por estado">
          <option value="">Todos los estados</option>
          @for (e of estados; track e) { <option [value]="e">{{ e }}</option> }
        </select>
        <button class="btn" (click)="verPdf()" [disabled]="generando()">
          {{ generando() ? 'Generando...' : 'Ver reporte PDF' }}
        </button>
      </div>
    </div>

    @if (global(); as g) {
      <div class="kpis">
        <div class="tarjeta kpi"><div class="tenue">Total de demos</div><div class="valor">{{ g.totalDemos }}</div></div>
        <div class="tarjeta kpi"><div class="tenue">Artistas</div><div class="valor">{{ g.totalArtistas }}</div></div>
        @for (r of g.porEstado; track r.estado) {
          <button class="tarjeta kpi" style="text-align:left;cursor:pointer;color:inherit;font:inherit"
                  (click)="estado = r.estado; cargarDemos()">
            <div class="barra-color" [style.background]="color(r.estado)"></div>
            <div class="tenue">{{ r.estado }}</div>
            <div class="valor">{{ r.total }} <small>{{ r.porcentaje }}%</small></div>
          </button>
        }
      </div>
      <div class="apilada" aria-label="Distribucion por estado">
        @for (r of g.porEstado; track r.estado) {
          <div [style.width.%]="r.porcentaje" [style.background]="color(r.estado)" [title]="r.estado + ': ' + r.total"></div>
        }
      </div>
    }

    <section class="tarjeta">
      <h2>{{ estado ? 'Demos en estado ' + estado : 'Todos los demos' }} ({{ demos().length }})</h2>
      <table class="tabla">
        <thead><tr><th>#</th><th>Demo</th><th>Artista</th><th>Genero</th><th>Estado</th><th>Actualizado</th></tr></thead>
        <tbody>
          @for (d of demos(); track d.idDemo) {
            <tr>
              <td>{{ d.idDemo }}</td>
              <td><a [routerLink]="['/demos', d.idDemo]">{{ d.nombreDemo }}</a></td>
              <td>{{ d.artista }}</td>
              <td>{{ d.genero }}</td>
              <td><app-estado [valor]="d.estadoActual" /></td>
              <td>{{ d.ultimaActualizacion | date: 'dd/MM/yyyy HH:mm' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="vacio">Sin demos</td></tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class ReportesPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);

  protected readonly estados = ESTADOS;
  protected readonly global = signal<ReporteGlobal | null>(null);
  protected readonly demos = signal<Demo[]>([]);
  protected readonly generando = signal(false);
  protected estado = '';

  ngOnInit(): void {
    this.api.reporteGlobal().subscribe({ next: (g) => this.global.set(g), error: (e) => this.avisos.errorHttp(e) });
    this.cargarDemos();
  }

  cargarDemos(): void {
    this.api.demos({ estado: this.estado }).subscribe({
      next: (d) => this.demos.set(d),
      error: (e) => this.avisos.errorHttp(e),
    });
  }

  verPdf(): void {
    this.generando.set(true);
    this.api.reportePdf(this.estado || undefined).subscribe({
      next: (pdf) => {
        window.open(URL.createObjectURL(pdf), '_blank');
        this.generando.set(false);
      },
      error: (e) => {
        this.avisos.errorHttp(e);
        this.generando.set(false);
      },
    });
  }

  color(estado: string): string {
    return COLORES[estado] ?? '#8b97ab';
  }
}
