import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Stage } from '../core/modeles';
import { Session } from '../core/session';
import { EtatErreur, Squelette, Statut } from '../partage/composants';
import { Icone } from '../partage/icones';
import { FormulaireStage } from './formulaire-stage';
import { SuiviStage } from './suivi-stage';

const ACTIFS = ['PROPOSE', 'EN_COURS', 'TERMINE'];

@Component({
  imports: [
    DatePipe,
    RouterLink,
    Statut,
    FormulaireStage,
    SuiviStage,
    Icone,
    EtatErreur,
    Squelette,
  ],
  template: `
    @if (erreur()) {
      <app-etat-erreur (reessayer)="charger()" />
    } @else if (historique()) {
      @if (actif(); as stage) {
        <app-suivi-stage [id]="stage.id" mode="etudiant" (change)="charger()" />
      } @else {
        <header class="page">
          <div>
            <h1>Bonjour {{ session.compte()?.prenom }}</h1>
            <p>Déposez votre proposition de stage pour lancer l’affectation d’un encadrant.</p>
          </div>
        </header>
        <section class="bloc">
          <h2>
            <app-icone nom="stage" [taille]="18" />
            <span>Proposer un stage</span>
          </h2>
          <p class="aide">
            L’administration affecte ensuite un encadrant, puis le suivi en cinq étapes commence.
          </p>
          <app-formulaire-stage (enregistre)="charger()" />
        </section>
      }
      @if (anciens().length) {
        <section class="bloc">
          <h2>
            <app-icone nom="dossier" [taille]="18" />
            <span>Stages clôturés</span>
          </h2>
          @for (s of anciens(); track s.id) {
            <div class="ligne">
              <div>
                <a [routerLink]="['/etudiant/stages', s.id]"
                  ><strong>{{ s.sujet }}</strong></a
                >
                <p>
                  {{ s.entrepriseNom }}, du {{ s.dateDebut | date: 'd MMM y' }} au
                  {{ s.dateFin | date: 'd MMM y' }}
                </p>
              </div>
              <app-statut [code]="s.statut" />
            </div>
          }
        </section>
      }
    } @else {
      <app-squelette variante="dossier" />
    }
  `,
})
export class EspaceEtudiant {
  private readonly api = inject(Api);
  private readonly actions = inject(Actions);
  protected readonly session = inject(Session);
  private readonly etudiantId = this.session.etudiantId()!;
  protected readonly historique = signal<Stage[] | null>(null);
  protected readonly erreur = signal(false);
  protected readonly actif = computed(() =>
    this.historique()?.find((s) => ACTIFS.includes(s.statut)),
  );
  protected readonly anciens = computed(() =>
    (this.historique() ?? []).filter((s) => !ACTIFS.includes(s.statut)),
  );

  constructor() {
    this.charger();
  }

  protected charger(): void {
    this.erreur.set(false);
    this.actions.charger(
      this.api.historique(this.etudiantId),
      (r) => this.historique.set(r),
      () => this.erreur.set(true),
    );
  }
}
