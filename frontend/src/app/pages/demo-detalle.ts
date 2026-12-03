import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService, esArchivoDelApi } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Autorizacion, Catalogo, Contrato, Demo, LogEstado } from '../core/models';
import { SesionService } from '../core/sesion.service';
import { EstadoBadge } from '../shared/estado';
import { Portada } from '../shared/portada';

@Component({
  selector: 'app-demo-detalle',
  imports: [FormsModule, RouterLink, DatePipe, EstadoBadge, Portada],
  styles: `
    .cabecera { display: grid; grid-template-columns: 240px 1fr; gap: 1.5rem; align-items: start; }
    @media (max-width: 700px) { .cabecera { grid-template-columns: 1fr; } }
    .cabecera app-portada { border-radius: var(--radio); overflow: hidden; display: block; }
    dl { display: grid; grid-template-columns: max-content 1fr; gap: .35rem 1rem; margin: 1rem 0; }
    dt { color: var(--tenue); }
    dd { margin: 0; }
    .linea { border-left: 2px solid var(--borde); padding-left: 1rem; display: grid; gap: 1rem; }
    .paso { position: relative; }
    .paso::before { content: ''; position: absolute; left: -1.4rem; top: .35rem; width: .7rem; height: .7rem;
      border-radius: 50%; background: var(--acento); }
    .sin-archivo { padding: .8rem; border: 1px dashed var(--borde); border-radius: 8px; color: var(--tenue); }
  `,
  template: `
    <p><a routerLink="/demos">← Volver a demos</a></p>
    @if (demo(); as d) {
      <section class="tarjeta cabecera">
        <app-portada [url]="d.portadaLink" [titulo]="d.nombreDemo" />
        <div>
          <div class="fila"><app-estado [valor]="d.estadoActual" /> <small>Folio #{{ d.idDemo }}</small></div>
          <h1 style="margin-top:.5rem">{{ d.nombreDemo }}</h1>
          <div class="tenue">{{ d.artista }}</div>
          <dl>
            <dt>Genero</dt><dd>{{ d.genero }}</dd>
            <dt>Album</dt><dd>{{ d.album || '-' }} @if (d.nPista) { · pista {{ d.nPista }} } @if (d.nDisco) { · disco {{ d.nDisco }} }</dd>
            <dt>Anio</dt><dd>{{ d.anio }}</dd>
            <dt>Tempo</dt><dd>{{ d.bpm ? d.bpm + ' BPM' : '-' }}</dd>
            <dt>Subido</dt><dd>{{ d.fechaSubida | date: 'longDate' }}</dd>
            <dt>Compartible</dt><dd>{{ d.compartir ? 'Si' : 'No' }}</dd>
          </dl>
          @if (audioValido()) {
            <audio [src]="d.dirLink" controls preload="metadata"></audio>
            <p><a [href]="d.dirLink + '/descargar'">Descargar .mp3</a></p>
          } @else {
            <div class="sin-archivo">Este demo de prueba no tiene audio cargado ({{ d.dirLink }}).</div>
          }
          @if (puedeEditar()) {
            <div class="fila" style="margin-top:1rem">
              <label class="btn secundario chico">Cambiar portada
                <input type="file" hidden accept="image/jpeg,image/png,image/webp" (change)="cambiarPortada($event)" />
              </label>
              <label class="btn secundario chico">Reemplazar audio
                <input type="file" hidden accept=".mp3,audio/mpeg" (change)="cambiarAudio($event)" />
              </label>
              @if (sesion.esPersonal()) {
                <button class="btn secundario chico" (click)="reenviar()">Reenviar correo al artista</button>
                <button class="btn peligro chico" (click)="eliminar()">Eliminar demo</button>
              }
            </div>
          }
        </div>
      </section>

      <div class="dos-col" style="margin-top:1rem">
        <section class="tarjeta">
          <h2>Bitacora de estados</h2>
          <div class="linea">
            @for (l of historial(); track l.idLog) {
              <div class="paso">
                <div class="fila"><app-estado [valor]="l.estado" /> <small>{{ l.fechaCambio | date: 'dd/MM/yyyy HH:mm' }}</small></div>
                <div>{{ l.observaciones || 'Sin observaciones' }}</div>
                <small>por {{ l.responsable }}</small>
              </div>
            }
          </div>

          @if (sesion.esPersonal()) {
            <h2 style="margin-top:1.5rem">Evaluar</h2>
            <div class="rejilla">
              <label>Nuevo estado
                <select [(ngModel)]="nuevoEstado">
                  <option [ngValue]="null" disabled>Selecciona...</option>
                  @for (e of estados(); track e.id) {
                    <option [ngValue]="e.id" [disabled]="e.nombre === d.estadoActual">{{ e.nombre }}</option>
                  }
                </select>
              </label>
              <label>Observaciones <textarea rows="3" maxlength="500" [(ngModel)]="observaciones"></textarea></label>
              <small>Se avisara al artista por correo. Al aprobar se genera el contrato y se le envia adjunto.</small>
              <button class="btn" [disabled]="!nuevoEstado || guardando()" (click)="cambiarEstado()">Guardar evaluacion</button>
            </div>
          }
        </section>

        <section class="tarjeta">
          <h2>Contrato</h2>
          @if (contrato(); as c) {
            <p><a [href]="c.urlContratoG" target="_blank" rel="noopener">Ver contrato generado (PDF)</a></p>
            @if (c.urlContratoF) {
              <p>Firmado: <a [href]="c.urlContratoF" target="_blank" rel="noopener">ver contrato firmado</a></p>
            } @else {
              <p class="tenue">Pendiente de firma por el artista.</p>
            }
            @if (esDueno() || sesion.esPersonal()) {
              <label class="btn secundario chico">{{ c.urlContratoF ? 'Reemplazar' : 'Subir' }} contrato firmado (PDF)
                <input type="file" hidden accept="application/pdf" (change)="subirFirmado($event, c)" />
              </label>
            }
          } @else {
            <p class="tenue">Se genera automaticamente cuando el demo se aprueba.</p>
          }

          <h2 style="margin-top:1.5rem">Autorizacion del artista</h2>
          @if (autorizacion(); as a) {
            <p>{{ a.autorizado ? 'El artista autorizo' : 'El artista no autorizo' }} el {{ a.fechaAutoriz | date: 'longDate' }}.</p>
          } @else if (esDueno() && d.estadoActual === 'Aprobado') {
            <p>Tu demo fue aprobado. ¿Aceptas la propuesta del sello?</p>
            <div class="fila">
              <button class="btn" (click)="autorizar(true)">Acepto</button>
              <button class="btn peligro" (click)="autorizar(false)">No acepto</button>
            </div>
          } @else {
            <p class="tenue">Sin respuesta del artista.</p>
          }
        </section>
      </div>
    } @else {
      <p class="cargando">Cargando...</p>
    }
  `,
})
export class DemoDetallePage implements OnInit {
  /** Id de la ruta /demos/:id (enlazado con withComponentInputBinding). */
  readonly id = input.required<string>();

  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);
  private readonly router = inject(Router);
  protected readonly sesion = inject(SesionService);

  protected readonly demo = signal<Demo | null>(null);
  protected readonly historial = signal<LogEstado[]>([]);
  protected readonly contrato = signal<Contrato | null>(null);
  protected readonly autorizacion = signal<Autorizacion | null>(null);
  protected readonly estados = signal<Catalogo[]>([]);
  protected readonly guardando = signal(false);
  protected nuevoEstado: number | null = null;
  protected observaciones = '';

  protected readonly audioValido = computed(() => esArchivoDelApi(this.demo()?.dirLink));
  protected readonly esDueno = computed(() => this.demo()?.idPersona === this.sesion.sesion()?.idPersona);
  protected readonly puedeEditar = computed(() => this.esDueno() || this.sesion.esPersonal());

  ngOnInit(): void {
    this.api.catalogo('estados').subscribe((e) => this.estados.set(e));
    this.cargar();
  }

  cargar(): void {
    const id = Number(this.id());
    // contrato y autorizacion responden 404 si no existen: se tratan como "sin registro"
    forkJoin({
      demo: this.api.demo(id),
      historial: this.api.historial(id),
      contrato: this.api.contratoDeDemo(id).pipe(catchError(() => of(null))),
      autorizacion: this.api.autorizacionDeDemo(id).pipe(catchError(() => of(null))),
    }).subscribe({
      next: (r) => {
        this.demo.set(r.demo);
        this.historial.set(r.historial);
        this.contrato.set(r.contrato);
        this.autorizacion.set(r.autorizacion);
      },
      error: (e) => {
        this.avisos.errorHttp(e);
        this.router.navigate(['/demos']);
      },
    });
  }

  cambiarEstado(): void {
    this.guardando.set(true);
    this.api.cambiarEstado(this.demo()!.idDemo, this.sesion.sesion()!.idPersona, this.nuevoEstado!, this.observaciones)
      .subscribe({
        next: (l) => {
          this.avisos.ok(`Estado cambiado a ${l.estado}. Se notifico al artista.`);
          this.nuevoEstado = null;
          this.observaciones = '';
          this.guardando.set(false);
          this.cargar();
        },
        error: (e) => {
          this.avisos.errorHttp(e);
          this.guardando.set(false);
        },
      });
  }

  cambiarPortada(ev: Event): void {
    const f = (ev.target as HTMLInputElement).files?.[0];
    if (f) this.api.cambiarPortada(this.demo()!.idDemo, f).subscribe(this.tras('Portada actualizada'));
  }

  cambiarAudio(ev: Event): void {
    const f = (ev.target as HTMLInputElement).files?.[0];
    if (f) this.api.cambiarAudio(this.demo()!.idDemo, f).subscribe(this.tras('Audio reemplazado'));
  }

  subirFirmado(ev: Event, c: Contrato): void {
    const f = (ev.target as HTMLInputElement).files?.[0];
    if (f) this.api.subirContratoFirmado(c.idContrato, f).subscribe(this.tras('Contrato firmado guardado'));
  }

  autorizar(si: boolean): void {
    this.api.autorizar(this.demo()!.idDemo, this.sesion.sesion()!.idPersona, si)
      .subscribe(this.tras('Respuesta registrada'));
  }

  reenviar(): void {
    this.api.reenviarNotificacion(this.demo()!.idDemo).subscribe({
      next: (r) => this.avisos.ok(`Correo enviado a ${r.destinatario}`),
      error: (e) => this.avisos.errorHttp(e),
    });
  }

  eliminar(): void {
    if (!confirm('Se eliminara el demo con su audio, bitacora y contrato. ¿Continuar?')) return;
    this.api.eliminarDemo(this.demo()!.idDemo).subscribe({
      next: () => {
        this.avisos.ok('Demo eliminado');
        this.router.navigate(['/demos']);
      },
      error: (e) => this.avisos.errorHttp(e),
    });
  }

  /** Observador comun: muestra el aviso y recarga la pagina. */
  private tras(mensaje: string) {
    return {
      next: () => {
        this.avisos.ok(mensaje);
        this.cargar();
      },
      error: (e: unknown) => this.avisos.errorHttp(e),
    };
  }
}
