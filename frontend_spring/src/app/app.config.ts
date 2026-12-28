import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeFr from '@angular/common/locales/fr';
import {
  ApplicationConfig,
  LOCALE_ID,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';

import { routes } from './app.routes';
import { Session, sessionExpiree } from './core/session';

registerLocaleData(localeFr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([sessionExpiree])),
    // Les adresses en « # » évitent d'ajouter des routes de secours côté Spring Boot.
    provideRouter(routes, withHashLocation(), withComponentInputBinding()),
    provideAppInitializer(() => inject(Session).reprendre()),
    { provide: LOCALE_ID, useValue: 'fr' },
  ],
};
