import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AvisoService } from './core/aviso.service';
import { SesionService } from './core/sesion.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (sesion.iniciada()) {
      <header class="barra">
        <a class="marca" routerLink="/demos">
          <span class="disco" aria-hidden="true"></span>
          <span>MiniMusic <b>RCRDS</b></span>
        </a>
        <nav>
          <a routerLink="/demos" routerLinkActive="activo" [routerLinkActiveOptions]="{ exact: true }">Demos</a>
          <a routerLink="/demos/nuevo" routerLinkActive="activo">Subir demo</a>
          @if (sesion.esPersonal()) {
            <a routerLink="/reportes" routerLinkActive="activo">Reportes</a>
            <a routerLink="/personas" routerLinkActive="activo">Personas</a>
            <a routerLink="/catalogos" routerLinkActive="activo">Catalogos</a>
            <a routerLink="/correo" routerLinkActive="activo">Correo</a>
          }
        </nav>
        <div class="usuario">
          <span>{{ sesion.sesion()?.nombre }} <small>{{ sesion.sesion()?.rol }}</small></span>
          <button class="btn fantasma" (click)="salir()">Salir</button>
        </div>
      </header>
    }
    <main [class.sin-barra]="!sesion.iniciada()">
      <router-outlet />
    </main>
    <div class="avisos" aria-live="polite">
      @for (a of avisos.avisos(); track a.id) {
        <div class="aviso" [class.error]="a.tipo === 'error'" (click)="avisos.quitar(a.id)">{{ a.texto }}</div>
      }
    </div>
  `,
})
export class App {
  protected readonly sesion = inject(SesionService);
  protected readonly avisos = inject(AvisoService);
  private readonly router = inject(Router);

  salir(): void {
    this.sesion.cerrar();
    this.router.navigate(['/login']);
  }
}
