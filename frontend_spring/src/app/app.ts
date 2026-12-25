import { Component, ElementRef, computed, effect, inject, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { Actions } from './core/actions';
import { Session } from './core/session';
import { Modale } from './partage/composants';

const MENUS: Record<string, { titre: string; liens: { texte: string; route: string }[] }> = {
  admin: {
    titre: 'Administration',
    liens: [
      { texte: 'Tableau de bord', route: '/admin' },
      { texte: 'Stages', route: '/admin/stages' },
      { texte: 'Étudiants', route: '/admin/etudiants' },
      { texte: 'Enseignants', route: '/admin/enseignants' },
      { texte: 'Entreprises', route: '/admin/entreprises' },
    ],
  },
  etudiant: { titre: 'Étudiant', liens: [{ texte: 'Mon stage', route: '/etudiant' }] },
  encadrant: { titre: 'Encadrant', liens: [{ texte: 'Mes stagiaires', route: '/encadrant' }] },
};

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Modale],
  templateUrl: './app.html',
})
export class App {
  protected readonly actions = inject(Actions);
  protected readonly session = inject(Session);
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
