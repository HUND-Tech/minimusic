import { registerLocaleData } from '@angular/common';
import localeEs from '@angular/common/locales/es-MX';
import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';
import { routes } from './app.routes';

registerLocaleData(localeEs);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(),
    { provide: LOCALE_ID, useValue: 'es-MX' },
    // Rutas con # (/#/demos): el servidor del API puede servir la aplicacion sin reglas extra
    provideRouter(routes, withHashLocation(), withComponentInputBinding()),
  ],
};
