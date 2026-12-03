import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AvisoService } from '../core/aviso.service';
import { Catalogo, Persona, PersonaRequest } from '../core/models';

@Component({
  selector: 'app-personas',
  imports: [ReactiveFormsModule, FormsModule],
  styles: `form { display: grid; gap: 1rem; } h3 { margin-top: .5rem; color: var(--tenue); font-size: .9rem; }`,
  template: `
    <div class="encabezado">
      <h1>Personas</h1>
      <div class="fila">
        <select [(ngModel)]="filtroRol" (change)="cargar()" aria-label="Filtrar por rol">
          <option [ngValue]="undefined">Todos los roles</option>
          @for (r of roles(); track r.id) { <option [ngValue]="r.id">{{ r.nombre }}</option> }
        </select>
        <button class="btn" (click)="nueva()">+ Nueva persona</button>
      </div>
    </div>

    @if (editando() !== undefined) {
      <form class="tarjeta" [formGroup]="form" (ngSubmit)="guardar()" style="margin-bottom:1rem">
        <h2>{{ editando() ? 'Editar persona #' + editando() : 'Nueva persona' }}</h2>
        <div class="campos">
          <label>Nombre * <input formControlName="nombre" /></label>
          <label>Apellido paterno * <input formControlName="apellidoP" /></label>
          <label>Apellido materno <input formControlName="apellidoM" /></label>
          <label>Nombre artistico <input formControlName="nombreArts" /></label>
          <label>Correo * <input type="email" formControlName="email" /></label>
          <label>Rol *
            <select formControlName="idRol">
              @for (r of roles(); track r.id) { <option [ngValue]="r.id">{{ r.nombre }}</option> }
            </select>
          </label>
          <label>Lada <input formControlName="telCode" placeholder="+52" /></label>
          <label>Telefono <input formControlName="telefono" /></label>
        </div>
        <h3>Direccion (opcional)</h3>
        <div class="campos" formGroupName="direccion">
          <label class="ancho">Calle y numero <input formControlName="lineaDireccion1" /></label>
          <label>Interior / referencia <input formControlName="lineaDireccion2" /></label>
          <label>Codigo postal <input formControlName="codigoPostal" /></label>
          <label>Ciudad <input formControlName="ciudadLocalidad" /></label>
          <label>Pais (ISO, 2 letras) <input formControlName="codigoPaisIso" maxlength="2" placeholder="MX" /></label>
        </div>
        @if (!editando()) {
          <h3>Cuenta de acceso (opcional)</h3>
          <div class="campos">
            <label>Usuario <input formControlName="usuario" autocomplete="off" /></label>
            <label>Contrasena <input type="password" formControlName="password" autocomplete="new-password" /></label>
          </div>
        }
        <div class="fila">
          <button class="btn" type="submit" [disabled]="form.invalid">Guardar</button>
          <button class="btn fantasma" type="button" (click)="editando.set(undefined)">Cancelar</button>
        </div>
      </form>
    }

    <section class="tarjeta">
      <table class="tabla">
        <thead><tr><th>#</th><th>Nombre</th><th>Nombre artistico</th><th>Correo</th><th>Rol</th><th>Ciudad</th><th></th></tr></thead>
        <tbody>
          @for (p of personas(); track p.idPersona) {
            <tr>
              <td>{{ p.idPersona }}</td>
              <td>{{ p.nombre }} {{ p.apellidoP }} {{ p.apellidoM }}</td>
              <td>{{ p.nombreArts || '-' }}</td>
              <td>{{ p.email }}</td>
              <td>{{ p.rol }}</td>
              <td>{{ p.direccion?.ciudadLocalidad || '-' }}</td>
              <td class="fila">
                <button class="btn secundario chico" (click)="editar(p)">Editar</button>
                <button class="btn peligro chico" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class PersonasPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly avisos = inject(AvisoService);

  protected readonly personas = signal<Persona[]>([]);
  protected readonly roles = signal<Catalogo[]>([]);
  /** undefined = formulario cerrado, null = alta, numero = edicion. */
  protected readonly editando = signal<number | null | undefined>(undefined);
  protected filtroRol?: number;

  protected readonly form = inject(FormBuilder).nonNullable.group({
    nombre: ['', Validators.required],
    apellidoP: ['', Validators.required],
    apellidoM: [''],
    nombreArts: [''],
    email: ['', [Validators.required, Validators.email]],
    idRol: [1, Validators.required],
    telCode: [''],
    telefono: [''],
    direccion: inject(FormBuilder).nonNullable.group({
      lineaDireccion1: [''],
      lineaDireccion2: [''],
      codigoPostal: [''],
      ciudadLocalidad: [''],
      codigoPaisIso: [''],
    }),
    usuario: [''],
    password: ['', Validators.minLength(6)],
  });

  ngOnInit(): void {
    this.api.catalogo('roles').subscribe((r) => this.roles.set(r));
    this.cargar();
  }

  cargar(): void {
    this.api.personas(this.filtroRol).subscribe({
      next: (p) => this.personas.set(p),
      error: (e) => this.avisos.errorHttp(e),
    });
  }

  nueva(): void {
    this.form.reset();
    this.editando.set(null);
  }

  editar(p: Persona): void {
    this.form.reset();
    this.form.patchValue({ nombre: p.nombre, apellidoP: p.apellidoP, email: p.email, idRol: p.idRol,
      apellidoM: p.apellidoM ?? '', nombreArts: p.nombreArts ?? '', telCode: p.telCode ?? '', telefono: p.telefono ?? '' });
    if (p.direccion) {
      this.form.controls.direccion.patchValue({ ...p.direccion, lineaDireccion2: p.direccion.lineaDireccion2 ?? '' });
    }
    this.editando.set(p.idPersona);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  guardar(): void {
    const v = this.form.getRawValue();
    const d = v.direccion;
    const req: PersonaRequest = {
      nombre: v.nombre, apellidoP: v.apellidoP, apellidoM: v.apellidoM, nombreArts: v.nombreArts,
      email: v.email, idRol: v.idRol, telCode: v.telCode, telefono: v.telefono,
      // La direccion se envia solo si se lleno la calle
      direccion: d.lineaDireccion1.trim() ? d : null,
    };
    const id = this.editando();
    const peticion = id ? this.api.actualizarPersona(id, req) : this.api.crearPersona(req);
    peticion.subscribe({
      next: (p) => {
        if (!id && v.usuario.trim() && v.password) {
          this.api.crearCuenta(v.usuario.trim(), v.password, p.idPersona).subscribe({
            next: () => this.avisos.ok('Persona y cuenta de acceso creadas'),
            error: (e) => this.avisos.errorHttp(e),
          });
        } else {
          this.avisos.ok('Persona guardada');
        }
        this.editando.set(undefined);
        this.cargar();
      },
      error: (e) => this.avisos.errorHttp(e),
    });
  }

  eliminar(p: Persona): void {
    if (!confirm(`¿Eliminar a ${p.nombre} ${p.apellidoP}?`)) return;
    this.api.eliminarPersona(p.idPersona).subscribe({
      next: () => {
        this.avisos.ok('Persona eliminada');
        this.cargar();
      },
      error: (e) => this.avisos.errorHttp(e),
    });
  }
}
