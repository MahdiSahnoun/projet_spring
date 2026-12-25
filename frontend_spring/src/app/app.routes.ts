import { Routes } from '@angular/router';
import { reserveA, versSonEspace } from './core/session';

const referentiel = () => import('./pages/referentiel').then((m) => m.Referentiel);
const suivi = () => import('./pages/suivi-stage').then((m) => m.SuiviStage);

export const routes: Routes = [
  {
    path: '',
    canActivate: [versSonEspace],
    loadComponent: () => import('./pages/connexion').then((m) => m.Connexion),
  },
  {
    path: 'admin',
    canActivate: [reserveA('ADMIN')],
    children: [
      {
        path: '',
        loadComponent: () => import('./pages/tableau-de-bord').then((m) => m.TableauDeBord),
      },
      { path: 'stages', loadComponent: () => import('./pages/stages').then((m) => m.Stages) },
      { path: 'stages/:id', loadComponent: suivi, data: { mode: 'admin' } },
      { path: 'etudiants', loadComponent: referentiel, data: { type: 'etudiants' } },
      { path: 'enseignants', loadComponent: referentiel, data: { type: 'enseignants' } },
      { path: 'entreprises', loadComponent: referentiel, data: { type: 'entreprises' } },
    ],
  },
  {
    path: 'etudiant',
    canActivate: [reserveA('ETUDIANT')],
    children: [
      {
        path: '',
        loadComponent: () => import('./pages/espace-etudiant').then((m) => m.EspaceEtudiant),
      },
      { path: 'stages/:id', loadComponent: suivi, data: { mode: 'etudiant' } },
    ],
  },
  {
    path: 'encadrant',
    canActivate: [reserveA('ENSEIGNANT')],
    children: [
      {
        path: '',
        loadComponent: () => import('./pages/espace-encadrant').then((m) => m.EspaceEncadrant),
      },
      { path: 'stages/:id', loadComponent: suivi, data: { mode: 'encadrant' } },
    ],
  },
  { path: '**', redirectTo: '' },
];
