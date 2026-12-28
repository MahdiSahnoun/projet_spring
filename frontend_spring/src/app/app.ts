import { Component, ElementRef, computed, effect, inject, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { Actions } from './core/actions';
import { Session } from './core/session';
import { Theme } from './core/theme';
import { Modale } from './partage/composants';
import { Icone, NomIcone } from './partage/icones';

interface LienMenu {
  texte: string;
  route: string;
  icone: NomIcone;
}

const MENUS: Record<string, { titre: string; liens: LienMenu[] }> = {
  admin: {
    titre: 'Administration',
    liens: [
      { texte: 'Tableau de bord', route: '/admin', icone: 'tableau' },
      { texte: 'Stages', route: '/admin/stages', icone: 'stage' },
      { texte: 'Étudiants', route: '/admin/etudiants', icone: 'etudiant' },
      { texte: 'Enseignants', route: '/admin/enseignants', icone: 'enseignant' },
      { texte: 'Entreprises', route: '/admin/entreprises', icone: 'entreprise' },
    ],
  },
  etudiant: {
    titre: 'Étudiant',
    liens: [{ texte: 'Mon stage', route: '/etudiant', icone: 'stage' }],
  },
  encadrant: {
    titre: 'Encadrant',
    liens: [{ texte: 'Mes stagiaires', route: '/encadrant', icone: 'utilisateurs' }],
  },
};

const ROLES: Record<string, string> = {
  ADMIN: 'Administrateur',
  ENSEIGNANT: 'Encadrant',
  ETUDIANT: 'Étudiant',
};

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Modale, Icone],
  templateUrl: './app.html',
})
export class App {
  protected readonly actions = inject(Actions);
  protected readonly session = inject(Session);
  protected readonly theme = inject(Theme);
  /** Les pages Thymeleaf sont servies par le back, sur son propre port. */
  protected readonly adresseSsr = `${location.protocol}//${location.hostname}:8080/`;
  private readonly router = inject(Router);
  private readonly zoneMessage = viewChild.required<ElementRef<HTMLElement>>('zoneMessage');

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((e) => e instanceof NavigationEnd),
      map((e) => e.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );
  protected readonly menu = computed(() => MENUS[this.url().split('/')[1] ?? '']);
  protected readonly initiales = computed(() => {
    const nom = this.session.compte()?.nomComplet?.trim();
    if (!nom) return '';
    return (
      nom
        .split(/\s+/)
        .slice(0, 2)
        .map((mot) => mot[0] ?? '')
        .join('')
        .toUpperCase() || 'U'
    );
  });
  protected readonly roleLibelle = computed(() => {
    const role = this.session.compte()?.role;
    return role ? (ROLES[role] ?? role) : '';
  });

  constructor() {
    // Un « popover » passe au-dessus des fenêtres modales, qui masqueraient sinon le message.
    effect(() => {
      const zone = this.zoneMessage().nativeElement;
      const visible = !!this.actions.message();
      if (!zone.showPopover) return;
      if (zone.matches(':popover-open')) zone.hidePopover();
      if (visible) zone.showPopover();
    });
  }

  protected fermerMessage(): void {
    this.actions.message.set(null);
  }

  protected deconnecter(): void {
    this.actions.executer(this.session.deconnecter(), 'Vous êtes déconnecté.', () =>
      this.router.navigate(['/']),
    );
  }

  protected accepter(): void {
    const demande = this.actions.confirmation();
    this.actions.confirmation.set(null);
    demande?.accepter();
  }
}
