import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SesionService } from './sesion.service';

/** Exige haber iniciado sesion. */
export const conSesion: CanActivateFn = () => {
  const sesion = inject(SesionService);
  return sesion.iniciada() || inject(Router).createUrlTree(['/login']);
};

/** Solo personal del sello (evaluadores y administradores). */
export const soloPersonal: CanActivateFn = () => {
  const sesion = inject(SesionService);
  return sesion.esPersonal() || inject(Router).createUrlTree(['/demos']);
};
