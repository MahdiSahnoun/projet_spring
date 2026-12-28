import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Reunion, Stage, libelle } from '../core/modeles';
import { Session } from '../core/session';
import { EtatErreur, EtatVide, Squelette, Statut } from '../partage/composants';
import { Icone } from '../partage/icones';

@Component({
  imports: [DatePipe, RouterLink, Statut, Icone, EtatVide, EtatErreur, Squelette],
  template: `
    <header class="page">
      <div>
        <h1>Bonjour {{ session.compte()?.prenom }}</h1>
        <p>Suivez l’avancement de vos stagiaires et vos prochaines réunions.</p>
      </div>
    </header>

    @if (erreur()) {
      <app-etat-erreur (reessayer)="charger()" />
    } @else if (stages(); as listeStages) {
      <div class="deux-tiers">
        <section class="bloc">
          <div class="titre">
            <h2>
              <app-icone nom="utilisateurs" [taille]="18" />
              <span>Mes stagiaires</span>
            </h2>
            <span class="compteur">
              {{ listeStages.length }} {{ listeStages.length > 1 ? 'stages' : 'stage' }}
            </span>
          </div>
          @for (s of listeStages; track s.id) {
            <div class="ligne">
              <div>
                <a [routerLink]="['/encadrant/stages', s.id]"
                  ><strong>{{ s.etudiantNom }}</strong></a
                >
                <p>{{ s.sujet }}, {{ s.entrepriseNom }}. Fin le {{ s.dateFin | date: 'd MMM y' }}</p>
              </div>
              <app-statut [code]="s.statut" />
            </div>
          } @empty {
            <app-etat-vide
              icone="utilisateurs"
              titre="Aucun stagiaire affecté"
              texte="Les stages qui vous seront confiés par l’administration apparaîtront ici."
            />
          }
        </section>

        <section class="bloc">
          <h2>
            <app-icone nom="calendrier" [taille]="18" />
            <span>Réunions à venir</span>
          </h2>
          @for (r of reunions(); track r.id) {
            <div class="rendez-vous">
              <time [attr.datetime]="r.dateReunion">{{
                r.dateReunion | date: "EEEE d MMMM 'à' HH:mm"
              }}</time>
              <a [routerLink]="['/encadrant/stages', r.stageId]">{{ nomEtudiant()[r.stageId] }}</a>
              <p>{{ r.ordreDuJour }} ({{ libelle(r.modeReunion).toLowerCase() }})</p>
            </div>
          } @empty {
            <app-etat-vide
              icone="calendrier"
              titre="Aucune réunion planifiée"
              texte="Ouvrez le dossier d’un stage en cours pour planifier un point de suivi."
            />
          }
        </section>
      </div>
    } @else {
      <app-squelette variante="cartes" />
    }
  `,
})
export class EspaceEncadrant {
  private readonly api = inject(Api);
  private readonly actions = inject(Actions);
  protected readonly session = inject(Session);
  private readonly id = this.session.enseignantId()!;
  protected readonly libelle = libelle;
  protected readonly stages = signal<Stage[] | null>(null);
  protected readonly reunions = signal<Reunion[]>([]);
  protected readonly erreur = signal(false);
  protected readonly nomEtudiant = computed<Record<number, string>>(() =>
    Object.fromEntries((this.stages() ?? []).map((s) => [s.id, s.etudiantNom])),
  );

  constructor() {
    this.charger();
  }

  protected charger(): void {
    this.erreur.set(false);
    this.stages.set(null);
    this.actions.charger(
      this.api.stagesEncadres(this.id),
      (r) => this.stages.set(r),
      () => this.erreur.set(true),
    );
    this.actions.charger(this.api.reunionsAVenir(this.id), (r) => this.reunions.set(r));
  }
}
