import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { RespuestaCorreo } from '../core/models';

@Component({
  selector: 'app-correo',
  imports: [ReactiveFormsModule],
  styles: `form { display: grid; gap: 1rem; max-width: 640px; }`,
  template: `
    <div class="encabezado"><h1>Enviar correo</h1></div>
    <p class="tenue">Envio por SMTP de Gmail. Las notificaciones de demos (recepcion, cambios de estado y
      contrato) se envian solas; aqui puedes mandar un mensaje libre con un archivo adjunto.</p>
    <form class="tarjeta" [formGroup]="form" (ngSubmit)="enviar()">
      <label>Destinatario * <input type="email" formControlName="destinatario" /></label>
      <label>Asunto * <input formControlName="asunto" maxlength="200" /></label>
      <label>Mensaje * <textarea rows="6" formControlName="mensaje"></textarea></label>
      <label class="zona-archivo">
        <input type="file" (change)="adjunto.set($any($event.target).files?.[0] ?? null)" />
        <strong>{{ adjunto()?.name ?? 'Adjuntar archivo (opcional, max. 20 MB)' }}</strong>
      </label>
      <button class="btn" type="submit" [disabled]="form.invalid || enviando()">
        {{ enviando() ? 'Enviando...' : 'Enviar' }}
      </button>
      @if (resultado(); as r) {
        <div class="tenue">✔ {{ r.mensaje }} a {{ r.destinatario }} {{ r.adjunto ? '(adjunto: ' + r.adjunto + ')' : '' }}</div>
      }
    </form>
  `,
})
export class CorreoPage {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);

  protected readonly adjunto = signal<File | null>(null);
  protected readonly enviando = signal(false);
  protected readonly resultado = signal<RespuestaCorreo | null>(null);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    destinatario: ['', [Validators.required, Validators.email]],
    asunto: ['', Validators.required],
    mensaje: ['', Validators.required],
  });

  enviar(): void {
    const datos = new FormData();
    for (const [k, v] of Object.entries(this.form.getRawValue())) datos.append(k, v);
    if (this.adjunto()) datos.append('archivo', this.adjunto()!);
    this.enviando.set(true);
    this.api.enviarCorreo(datos).subscribe({
      next: (r) => {
        this.resultado.set(r);
        this.avisos.ok('Correo enviado');
        this.enviando.set(false);
      },
      error: (e) => {
        this.avisos.errorHttp(e);
        this.enviando.set(false);
      },
    });
  }
}
