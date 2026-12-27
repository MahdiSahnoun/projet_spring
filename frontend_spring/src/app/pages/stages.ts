import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { PageResultat, Stage, StatutStage, libelle } from '../core/modeles';
import { EtatErreur, EtatVide, Squelette, Statut } from '../partage/composants';
import { Icone } from '../partage/icones';
import { Affectation } from './affectation';

@Component({
  imports: [DatePipe, RouterLink, Statut, Affectation, Icone, EtatVide, EtatErreur, Squelette],
  template: `
    <header class="page">
      <div>
        <h1>Stages</h1>
        @if (page(); as p) {
          <p class="compteur">
            {{ p.totalElements }} {{ p.totalElements > 1 ? 'stages' : 'stage' }}
          </p>
        }
      </div>
      <form class="recherche" (submit)="$event.preventDefault(); chercher(sujet.value)">
        <div class="champ-recherche">
          <app-icone class="icone-debut" nom="recherche" [taille]="16" />
          <input
            #sujet
            type="search"
            placeholder="Rechercher un sujet"
            aria-label="Rechercher un sujet"
            [value]="motCle()"
            (input)="motCle.set($any($event.target).value)"
          />
          @if (motCle()) {
            <button
              type="button"
              class="effacer"
              aria-label="Effacer la recherche"
              (click)="effacerRecherche()"
            >
              <app-icone nom="fermer" [taille]="15" />
            </button>
          }
        </div>
        <button class="bouton">Rechercher</button>
      </form>
    </header>

    <div class="filtres" role="group" aria-label="Filtrer par statut">
      <button type="button" [attr.aria-pressed]="!statut()" (click)="filtrer(null)">Tous</button>
      @for (s of statuts; track s) {
        <button type="button" [attr.aria-pressed]="statut() === s" (click)="filtrer(s)">
          {{ libelle(s) }}
        </button>
      }
    </div>

    @if (erreur()) {
      <app-etat-erreur (reessayer)="charger(0)" />
    } @else if (page(); as p) {
      <div class="tableau">
        <table>
          <thead>
            <tr>
              <th>Sujet</th>
              <th>Étudiant</th>
              <th>Entreprise</th>
              <th>Encadrant</th>
              <th>Période</th>
              <th>Statut</th>
              <th><span class="masque">Actions</span></th>
            </tr>
          </thead>
          <tbody>
            @for (s of p.content; track s.id) {
              <tr>
                <td>
                  <a [routerLink]="['/admin/stages', s.id]"
                    ><strong>{{ s.sujet }}</strong></a
                  >
                  @if (estEnRetard(s)) {
                    <span class="badge-retard">
                      <app-icone nom="horloge" [taille]="12" />
                      <span>En retard</span>
                    </span>
                  }
                </td>
                <td>{{ s.etudiantNom }}</td>
                <td>{{ s.entrepriseNom }}</td>
                <td>{{ s.encadrantNom ?? 'Aucun' }}</td>
                <td class="date">
                  {{ s.dateDebut | date: 'dd/MM/yy' }} au {{ s.dateFin | date: 'dd/MM/yy' }}
                </td>
                <td><app-statut [code]="s.statut" /></td>
                <td class="actions">
                  @if ((s.statut === 'PROPOSE' || s.statut === 'EN_COURS') && !s.encadrantId) {
                    <button type="button" class="lien" (click)="aAffecter.set(s)">
                      <app-icone nom="utilisateurs" [taille]="15" />
                      <span>Affecter</span>
                    </button>
                  }
                  @if (s.statut !== 'VALIDE' && s.statut !== 'ANNULE') {
                    <button type="button" class="lien danger" (click)="annuler(s)">
                      <app-icone nom="fermer" [taille]="15" />
                      <span>Annuler</span>
                    </button>
                  }
                </td>
              </tr>
            } @empty {
              <tr>
                <td colspan="7">
                  <app-etat-vide
                    icone="stage"
                    titre="Aucun stage trouvé"
                    texte="Aucun stage ne correspond aux critères de recherche ou au statut sélectionné."
                    [action]="statut() || motCle() ? 'Réinitialiser les filtres' : ''"
                    (cliquer)="effacerRecherche()"
                  />
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      @if (p.totalPages > 1) {
        <nav class="pagination" aria-label="Pagination">
          <button type="button" class="bouton" [disabled]="p.first" (click)="charger(p.number - 1)">
            <app-icone nom="chevron-gauche" [taille]="16" />
            <span>Précédent</span>
          </button>
          <span>Page {{ p.number + 1 }} sur {{ p.totalPages }}</span>
          <button type="button" class="bouton" [disabled]="p.last" (click)="charger(p.number + 1)">
            <span>Suivant</span>
            <app-icone nom="chevron-droite" [taille]="16" />
          </button>
        </nav>
      }
    } @else {
      <app-squelette variante="tableau" [lignes]="6" />
    }

    @if (aAffecter(); as stage) {
      <app-affectation
        [stage]="stage"
        (fermer)="aAffecter.set(null)"
        (affecte)="aAffecter.set(null); charger(page()!.number)"
      />
    }
  `,
})
export class Stages {
  private readonly api = inject(Api);
  private readonly actions = inject(Actions);
  private readonly aujourdhui = new Date().toISOString().slice(0, 10);
  protected readonly libelle = libelle;
  protected readonly statuts: StatutStage[] = [
    'PROPOSE',
    'EN_COURS',
    'TERMINE',
    'VALIDE',
    'ANNULE',
  ];
  protected readonly statut = signal<StatutStage | null>(null);
  protected readonly motCle = signal('');
  protected readonly page = signal<PageResultat<Stage> | null>(null);
  protected readonly aAffecter = signal<Stage | null>(null);
  protected readonly erreur = signal(false);

  constructor() {
    this.charger(0);
  }

  protected estEnRetard(stage: Stage): boolean {
    return stage.statut === 'EN_COURS' && stage.dateFin < this.aujourdhui;
  }

  protected chercher(sujet: string): void {
    this.motCle.set(sujet.trim());
    this.statut.set(null);
    this.charger(0);
  }

  protected effacerRecherche(): void {
    this.motCle.set('');
    this.statut.set(null);
    this.charger(0);
  }

  protected filtrer(statut: StatutStage | null): void {
    this.motCle.set('');
    this.statut.set(statut);
    this.charger(0);
  }

  protected charger(numero: number): void {
    this.erreur.set(false);
    this.actions.charger(
      this.api.rechercherStages(this.motCle(), this.statut(), numero),
      (r) => {
        // La dernière ligne d'une page peut disparaître après un changement de statut.
        if (!r.content.length && numero > 0) this.charger(numero - 1);
        else this.page.set(r);
      },
      () => this.erreur.set(true),
    );
  }

  protected annuler(stage: Stage): void {
    this.actions.confirmer({
      titre: 'Annuler ce stage ?',
      texte: `Le stage « ${stage.sujet} » de ${stage.etudiantNom} sera clôturé et ses réunions planifiées annulées. Cette action est définitive.`,
      bouton: 'Annuler le stage',
      accepter: () =>
        this.actions.executer(this.api.annulerStage(stage.id), 'Stage annulé.', () =>
          this.charger(this.page()!.number),
        ),
    });
  }
}
