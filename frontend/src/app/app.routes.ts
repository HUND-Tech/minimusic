import { Routes } from '@angular/router';
import { conSesion, soloPersonal } from './core/guards';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login').then((m) => m.LoginPage) },
  {
    path: '',
    canActivate: [conSesion],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'demos' },
      { path: 'demos', loadComponent: () => import('./pages/demos').then((m) => m.DemosPage), title: 'Demos' },
      { path: 'demos/nuevo', loadComponent: () => import('./pages/demo-nuevo').then((m) => m.DemoNuevoPage), title: 'Subir demo' },
      { path: 'demos/:id', loadComponent: () => import('./pages/demo-detalle').then((m) => m.DemoDetallePage), title: 'Demo' },
      { path: 'reportes', canActivate: [soloPersonal], loadComponent: () => import('./pages/reportes').then((m) => m.ReportesPage), title: 'Reportes' },
      { path: 'personas', canActivate: [soloPersonal], loadComponent: () => import('./pages/personas').then((m) => m.PersonasPage), title: 'Personas' },
      { path: 'catalogos', canActivate: [soloPersonal], loadComponent: () => import('./pages/catalogos').then((m) => m.CatalogosPage), title: 'Catalogos' },
      { path: 'correo', canActivate: [soloPersonal], loadComponent: () => import('./pages/correo').then((m) => m.CorreoPage), title: 'Correo' },
    ],
  },
  { path: '**', redirectTo: '' },
];
