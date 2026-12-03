import { Component, OnInit, WritableSignal, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Catalogo, Persona } from '../core/models';
import { SesionService } from '../core/sesion.service';

const MB = 1024 * 1024;

@Component({
  selector: 'app-demo-nuevo',
  imports: [ReactiveFormsModule],
  styles: `
    .previa { width: 120px; height: 120px; object-fit: cover; border-radius: 8px; }
    form { display: grid; gap: 1.25rem; }
  `,
  template: `
    <div class="encabezado"><h1>Subir demo</h1></div>
    <form class="tarjeta" [formGroup]="form" (ngSubmit)="enviar()">
      <div class="dos-col">
        <label class="zona-archivo">
          <input type="file" accept=".mp3,audio/mpeg" (change)="elegirAudio($event)" />
          <span style="font-size:2rem">♪</span>
          <strong>{{ audio()?.name ?? 'Elige la pista .mp3' }}</strong>
          <small>{{ audio() ? tamanio(audio()!.size) : 'Obligatoria, maximo 20 MB' }}</small>
        </label>
        <label class="zona-archivo">
          <input type="file" accept="image/jpeg,image/png,image/webp" (change)="elegirPortada($event)" />
          @if (previa()) { <img class="previa" [src]="previa()" alt="Vista previa de la portada" /> }
          @else { <span style="font-size:2rem">▣</span> }
          <strong>{{ portada()?.name ?? 'Elige la portada' }}</strong>
          <small>Opcional: JPG, PNG o WEBP, maximo 5 MB</small>
        </label>
      </div>
      @if (audioUrl()) { <audio [src]="audioUrl()" controls></audio> }

      <div class="campos">
        <label class="ancho">Nombre del demo *
          <input formControlName="nombreDemo" maxlength="150" />
        </label>
        @if (!sesion.esArtista()) {
          <label>Artista *
            <select formControlName="idPersona">
              <option [ngValue]="null" disabled>Selecciona...</option>
              @for (a of artistas(); track a.idPersona) {
                <option [ngValue]="a.idPersona">{{ a.nombreArts || a.nombre + ' ' + a.apellidoP }}</option>
              }
            </select>
          </label>
        }
        <label>Genero *
          <select formControlName="idGenero">
            <option [ngValue]="null" disabled>Selecciona...</option>
            @for (g of generos(); track g.id) { <option [ngValue]="g.id">{{ g.nombre }}</option> }
          </select>
        </label>
        <label>Album <input formControlName="album" maxlength="150" /></label>
        <label>Anio * <input type="number" formControlName="anio" min="1900" max="2100" /></label>
        <label>No. de pista <input type="number" formControlName="nPista" min="1" max="255" /></label>
        <label>No. de disco <input type="number" formControlName="nDisco" min="1" max="255" /></label>
        <label>BPM <input type="number" formControlName="bpm" min="1" max="400" /></label>
        <label class="check"><input type="checkbox" formControlName="compartir" /> Se puede compartir publicamente</label>
      </div>

      <div class="fila">
        <button class="btn" type="submit" [disabled]="form.invalid || !audio() || enviando()">
          {{ enviando() ? 'Subiendo...' : 'Subir demo' }}
        </button>
        <button class="btn fantasma" type="button" (click)="router.navigate(['/demos'])">Cancelar</button>
      </div>
    </form>
  `,
})
export class DemoNuevoPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);
  protected readonly sesion = inject(SesionService);
  protected readonly router = inject(Router);

  protected readonly generos = signal<Catalogo[]>([]);
  protected readonly artistas = signal<Persona[]>([]);
  protected readonly audio = signal<File | null>(null);
  protected readonly portada = signal<File | null>(null);
  protected readonly audioUrl = signal<string | null>(null);
  protected readonly previa = signal<string | null>(null);
  protected readonly enviando = signal(false);

  protected readonly form = inject(FormBuilder).group({
    nombreDemo: ['', [Validators.required, Validators.maxLength(150)]],
    idPersona: [null as number | null, Validators.required],
    idGenero: [null as number | null, Validators.required],
    album: [''],
    anio: [new Date().getFullYear(), [Validators.required, Validators.min(1900), Validators.max(2100)]],
    nPista: [null as number | null, Validators.min(1)],
    nDisco: [null as number | null, Validators.min(1)],
    bpm: [null as number | null, [Validators.min(1), Validators.max(400)]],
    compartir: [false],
  });

  ngOnInit(): void {
    this.api.catalogo('generos').subscribe((g) => this.generos.set(g));
    if (this.sesion.esArtista()) {
      this.form.controls.idPersona.setValue(this.sesion.sesion()!.idPersona);
    } else {
      this.api.personas().subscribe((p) => this.artistas.set(p.filter((x) => x.rol === 'Artista')));
    }
  }

  elegirAudio(ev: Event): void {
    const f = archivo(ev);
    if (!f) return;
    if (!f.name.toLowerCase().endsWith('.mp3')) return this.avisos.error('La pista debe ser un archivo .mp3');
    if (f.size > 20 * MB) return this.avisos.error('La pista supera 20 MB');
    this.audio.set(f);
    this.reemplazarUrl(this.audioUrl, f);
  }

  elegirPortada(ev: Event): void {
    const f = archivo(ev);
    if (!f) return;
    if (!/^image\/(jpeg|png|webp)$/.test(f.type)) return this.avisos.error('La portada debe ser JPG, PNG o WEBP');
    if (f.size > 5 * MB) return this.avisos.error('La portada supera 5 MB');
    this.portada.set(f);
    this.reemplazarUrl(this.previa, f);
  }

  enviar(): void {
    const v = this.form.getRawValue();
    const datos = new FormData();
    for (const [k, valor] of Object.entries(v)) {
      if (valor !== null && valor !== '') datos.append(k, String(valor));
    }
    datos.append('audio', this.audio()!);
    if (this.portada()) datos.append('portada', this.portada()!);

    this.enviando.set(true);
    this.api.subirDemo(datos).subscribe({
      next: (d) => {
        this.avisos.ok(`Demo "${d.nombreDemo}" subido. Se envio una confirmacion al artista.`);
        this.router.navigate(['/demos', d.idDemo]);
      },
      error: (e) => {
        this.avisos.errorHttp(e);
        this.enviando.set(false);
      },
    });
  }

  tamanio(bytes: number): string {
    return (bytes / MB).toFixed(1) + ' MB';
  }

  private reemplazarUrl(destino: WritableSignal<string | null>, f: File): void {
    const anterior = destino();
    if (anterior) URL.revokeObjectURL(anterior);
    destino.set(URL.createObjectURL(f));
  }
}

function archivo(ev: Event): File | null {
  return (ev.target as HTMLInputElement).files?.[0] ?? null;
}
