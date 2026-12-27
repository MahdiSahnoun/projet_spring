import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Enseignant, Stage, Statistiques, libelle } from '../core/modeles';
import { EtatErreur, Modale, Squelette } from '../partage/composants';
import { Icone } from '../partage/icones';

interface Repartition {
  titre: string;
  lignes: { nom: string; valeur: number; part: number }[];
}

@Component({
  imports: [DecimalPipe, RouterLink, Icone, EtatErreur, Squelette, Modale],
  template: `
    <header class="page">
      <div>
        <h1>Tableau de bord</h1>
        <p>Vue d’ensemble des stages et de la progression.</p>
      </div>
      <div class="page-actions">
        <button type="button" class="bouton principal" (click)="ouvrirAffectation()">
          <app-icone nom="utilisateurs" [taille]="16" />
          <span>Affecter un encadrant</span>
        </button>
        <a class="bouton" routerLink="/admin/stages">
          <app-icone nom="stage" [taille]="16" />
          <span>Tous les stages</span>
        </a>
      </div>
    </header>

    @if (erreur()) {
      <app-etat-erreur (reessayer)="charger()" />
    } @else if (stats(); as s) {
      <dl class="indicateurs">
        <div>
          <div class="indicateur-tete">
            <dt>Stages enregistrés</dt>
            <span class="kpi-icone"><app-icone nom="stage" [taille]="18" /></span>
          </div>
          <dd>{{ s.nombreTotalStages }}</dd>
        </div>
        <div>
          <div class="indicateur-tete">
            <dt>Propositions sans encadrant</dt>
            <span class="kpi-icone"><app-icone nom="utilisateurs" [taille]="18" /></span>
          </div>
          <dd>{{ s.nombrePropositionsSansEncadrant }}</dd>
        </div>
        <div>
          <div class="indicateur-tete">
            <dt>Stages en retard</dt>
            <span class="kpi-icone"><app-icone nom="horloge" [taille]="18" /></span>
          </div>
          <dd>{{ s.nombreStagesEnRetard }}</dd>
        </div>
        <div>
          <div class="indicateur-tete">
            <dt>Étapes validées</dt>
            <span class="kpi-icone"><app-icone nom="verifier" [taille]="18" /></span>
          </div>
          <dd>{{ s.tauxEtapesValidees | number: '1.0-1' }} %</dd>
        </div>
      </dl>

      <div class="colonnes">
        @for (r of repartitions(); track r.titre) {
          <section class="bloc">
            <h2>{{ r.titre }}</h2>
            <table class="barres">
              <tbody>
                @for (l of r.lignes; track l.nom) {
                  <tr>
                    <th scope="row">{{ l.nom }}</th>
                    <td class="barre">
                      <div class="piste">
                        <span [style.width.%]="l.part"></span>
                      </div>
                    </td>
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
    } @else {
      <app-squelette variante="kpi" />
      <app-squelette variante="cartes" />
    }

    @if (modaleOuverte()) {
      <app-modale
        titre="Affecter un enseignant à un étudiant"
        (fermer)="modaleOuverte.set(false)"
      >
        <div class="champ" style="margin-bottom: 16px;">
          <label for="affectation-stage">Étudiant (stage actif)</label>
          <select id="affectation-stage" #stageSelect>
            <option value="">Choisir un étudiant…</option>
            @for (st of stagesActifs(); track st.id) {
              <option [value]="st.id">
                {{ st.etudiantNom }} — {{ st.sujet }} ({{ st.encadrantNom ?? 'Sans encadrant' }})
              </option>
            }
          </select>
          @if (!stagesActifs().length) {
            <p class="note">Aucun étudiant n’a de stage proposé ou en cours actuellement.</p>
          }
        </div>
        <div class="champ">
          <label for="affectation-enseignant">Enseignant encadrant</label>
          <select id="affectation-enseignant" #enseignantSelect>
            <option value="">Choisir un enseignant…</option>
            @for (ens of enseignants(); track ens.id) {
              <option [value]="ens.id">
                {{ ens.prenom }} {{ ens.nom }}{{ ens.departement ? ' (' + ens.departement + ')' : '' }}
              </option>
            }
          </select>
        </div>
        <div class="boutons">
          <button type="button" class="bouton" (click)="modaleOuverte.set(false)">Fermer</button>
          <button
            type="button"
            class="bouton principal"
            [disabled]="actions.occupe() || !stagesActifs().length"
            (click)="affecter(stageSelect.value, enseignantSelect.value)"
          >
            Affecter
          </button>
        </div>
      </app-modale>
    }
  `,
})
export class TableauDeBord {
  private readonly api = inject(Api);
  protected readonly actions = inject(Actions);
  protected readonly stats = signal<Statistiques | null>(null);
  protected readonly erreur = signal(false);
  protected readonly modaleOuverte = signal(false);
  protected readonly stagesActifs = signal<Stage[]>([]);
  protected readonly enseignants = signal<Enseignant[]>([]);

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
    this.erreur.set(false);
    this.stats.set(null);
    this.actions.charger(
      this.api.statistiques(),
      (r) => this.stats.set(r),
      () => this.erreur.set(true),
    );
  }

  protected ouvrirAffectation(): void {
    this.modaleOuverte.set(true);
    this.actions.charger(
      forkJoin([
        this.api.rechercherStages('', 'PROPOSE', 0, 100),
        this.api.rechercherStages('', 'EN_COURS', 0, 100),
        this.api.enseignants.lister(),
      ]),
      ([proposes, enCours, enseignants]) => {
        this.stagesActifs.set([...proposes.content, ...enCours.content]);
        this.enseignants.set(enseignants);
      },
    );
  }

  protected affecter(stageId: string, enseignantId: string): void {
    if (!stageId || !enseignantId) {
      this.actions.annoncer('Choisissez un étudiant et un enseignant.', true);
      return;
    }
    this.actions.executer(
      this.api.affecterEncadrant(Number(stageId), Number(enseignantId)),
      'Encadrant affecté.',
      () => {
        this.modaleOuverte.set(false);
        this.charger();
      },
    );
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
