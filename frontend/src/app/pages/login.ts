import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../core/api.service';
import { mensajeDeError } from '../core/aviso.service';
import { SesionService } from '../core/sesion.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  styles: `
    .fondo { min-height: 100vh; display: grid; place-items: center; padding: 1rem;
      background: radial-gradient(circle at 20% 20%, rgba(245, 158, 11, .15), transparent 40%),
                  radial-gradient(circle at 80% 80%, rgba(59, 130, 246, .12), transparent 40%), var(--fondo); }
    .caja { width: min(400px, 100%); display: grid; gap: 1rem; }
    .logo { display: flex; align-items: center; gap: .8rem; font-size: 1.5rem; }
    .logo .disco { width: 44px; height: 44px; animation: girar 4s linear infinite; }
    .logo b { color: var(--acento); }
    @keyframes girar { to { transform: rotate(360deg); } }
    .error { color: var(--peligro); font-size: .9rem; }
  `,
  template: `
    <div class="fondo">
      <form class="tarjeta caja" [formGroup]="form" (ngSubmit)="entrar()">
        <div class="logo"><span class="disco"></span><span>MiniMusic <b>RCRDS</b></span></div>
        <p class="tenue">Gestion de demos del departamento de Artistas y Repertorio.</p>
        <label>Usuario <input formControlName="usuario" autocomplete="username" /></label>
        <label>Contrasena <input type="password" formControlName="password" autocomplete="current-password" /></label>
        @if (error()) { <div class="error">{{ error() }}</div> }
        <button class="btn" type="submit" [disabled]="form.invalid || enviando()">
          {{ enviando() ? 'Entrando...' : 'Iniciar sesion' }}
        </button>
      </form>
    </div>
  `,
})
export class LoginPage {
  private readonly api = inject(ApiService);
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  protected readonly error = signal('');
  protected readonly enviando = signal(false);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    usuario: ['', Validators.required],
    password: ['', Validators.required],
  });

  entrar(): void {
    const { usuario, password } = this.form.getRawValue();
    this.enviando.set(true);
    this.error.set('');
    this.api.login(usuario, password).subscribe({
      next: (s) => {
        this.sesion.iniciar(s);
        this.router.navigate([s.rol === 'Artista' ? '/demos' : '/reportes']);
      },
      error: (e) => {
        this.error.set(mensajeDeError(e));
        this.enviando.set(false);
      },
    });
  }
}
