import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Stage, Statistiques, libelle } from '../core/modeles';
import { Affectation } from './affectation';

interface Repartition {
  titre: string;
  lignes: { nom: string; valeur: number; part: number }[];
}

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink, Affectation],
  template: `
    <header class="page">
      <h1>Tableau de bord</h1>
    </header>

    @if (stats(); as s) {
      <dl class="indicateurs">
        <div>
          <dt>Stages enregistrés</dt>
          <dd>{{ s.nombreTotalStages }}</dd>
        </div>
        <div>
          <dt>Propositions sans encadrant</dt>
          <dd>{{ s.nombrePropositionsSansEncadrant }}</dd>
        </div>
        <div>
          <dt>Stages en retard</dt>
          <dd>{{ s.nombreStagesEnRetard }}</dd>
        </div>
        <div>
          <dt>Étapes validées</dt>
          <dd>{{ s.tauxEtapesValidees | number: '1.0-1' }} %</dd>
        </div>
      </dl>
    }

    <section class="bloc">
      <h2>À affecter</h2>
      @for (stage of propositions(); track stage.id) {
        <div class="ligne">
          <div>
            <a [routerLink]="['/admin/stages', stage.id]"
              ><strong>{{ stage.sujet }}</strong></a
            >
            <p>
              {{ stage.etudiantNom }}, {{ stage.entrepriseNom }}. Début le
              {{ stage.dateDebut | date: 'd MMMM y' }}
            </p>
          </div>
          <button type="button" class="bouton principal" (click)="aAffecter.set(stage)">
            Affecter un encadrant
          </button>
        </div>
      } @empty {
        <p class="vide">Toutes les propositions ont un encadrant.</p>
      }
    </section>

    <div class="colonnes">
      @for (r of repartitions(); track r.titre) {
        <section class="bloc">
          <h2>{{ r.titre }}</h2>
          <table class="barres">
            <tbody>
              @for (l of r.lignes; track l.nom) {
                <tr>
                  <th scope="row">{{ l.nom }}</th>
                  <td class="barre"><span [style.width.%]="l.part"></span></td>
                  <td class="valeur">{{ l.valeur }}</td>
                </tr>
              } @empty {
                <tr>
                  <td class="vide">Aucune donnée pour le moment.</td>
                </tr>
              }
            </tbody>
          </table>
        </section>
      }
    </div>

    @if (aAffecter(); as stage) {
      <app-affectation
        [stage]="stage"
        (fermer)="aAffecter.set(null)"
        (affecte)="aAffecter.set(null); charger()"
      />
    }
  `,
})
export class TableauDeBord {
  private readonly api = inject(Api);
  private readonly actions = inject(Actions);
  protected readonly stats = signal<Statistiques | null>(null);
  protected readonly propositions = signal<Stage[]>([]);
  protected readonly aAffecter = signal<Stage | null>(null);

  protected readonly repartitions = computed<Repartition[]>(() => {
    const s = this.stats();
    if (!s) return [];
    return [
      this.repartir('Stages par statut', s.nombreStagesParStatut),
      this.repartir('Stages par entreprise', s.nombreStagesParEntreprise),
      this.repartir('Stages par encadrant', s.nombreStagesParEncadrant),
    ];
  });

  constructor() {
    this.charger();
  }

  protected charger(): void {
    this.actions.charger(this.api.statistiques(), (r) => this.stats.set(r));
    this.actions.charger(this.api.propositions(), (r) => this.propositions.set(r));
  }

  private repartir(titre: string, valeurs: Record<string, number>): Repartition {
    const entrees = Object.entries(valeurs);
    const max = Math.max(1, ...entrees.map(([, v]) => v));
    return {
      titre,
      lignes: entrees.map(([nom, valeur]) => ({
        nom: libelle(nom),
        valeur,
        part: (valeur / max) * 100,
      })),
    };
  }
}
