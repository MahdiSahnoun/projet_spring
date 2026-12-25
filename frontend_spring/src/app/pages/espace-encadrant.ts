import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Reunion, Stage, libelle } from '../core/modeles';
import { Session } from '../core/session';
import { Statut } from '../partage/composants';

@Component({
  imports: [DatePipe, RouterLink, Statut],
  template: `
    <header class="page">
      <h1>Bonjour {{ session.compte()?.prenom }}</h1>
    </header>

    <div class="deux-tiers">
      <section class="bloc">
        <h2>Mes stagiaires</h2>
        @for (s of stages(); track s.id) {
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
          <p class="vide">Aucun stage ne vous est affecté pour le moment.</p>
        }
      </section>

      <section class="bloc">
        <h2>Réunions à venir</h2>
        @for (r of reunions(); track r.id) {
          <div class="rendez-vous">
            <time [attr.datetime]="r.dateReunion">{{
              r.dateReunion | date: "EEEE d MMMM 'à' HH:mm"
            }}</time>
            <a [routerLink]="['/encadrant/stages', r.stageId]">{{ nomEtudiant()[r.stageId] }}</a>
            <p>{{ r.ordreDuJour }} ({{ libelle(r.modeReunion).toLowerCase() }})</p>
          </div>
        } @empty {
          <p class="vide">Aucune réunion planifiée. Ouvrez un stage en cours pour en créer une.</p>
        }
      </section>
    </div>
  `,
})
export class EspaceEncadrant {
  private readonly api = inject(Api);
  private readonly actions = inject(Actions);
  protected readonly session = inject(Session);
  private readonly id = this.session.enseignantId()!;
  protected readonly libelle = libelle;
  protected readonly stages = signal<Stage[]>([]);
  protected readonly reunions = signal<Reunion[]>([]);
  protected readonly nomEtudiant = computed<Record<number, string>>(() =>
    Object.fromEntries(this.stages().map((s) => [s.id, s.etudiantNom])),
  );

  constructor() {
    this.actions.charger(this.api.stagesEncadres(this.id), (r) => this.stages.set(r));
    this.actions.charger(this.api.reunionsAVenir(this.id), (r) => this.reunions.set(r));
  }
}
