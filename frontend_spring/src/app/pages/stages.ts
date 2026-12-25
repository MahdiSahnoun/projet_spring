import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { PageResultat, Stage, StatutStage, libelle } from '../core/modeles';
import { Statut } from '../partage/composants';
import { Affectation } from './affectation';

@Component({
  imports: [DatePipe, RouterLink, Statut, Affectation],
  template: `
    <header class="page">
      <h1>Stages</h1>
      <form class="recherche" (submit)="$event.preventDefault(); chercher(sujet.value)">
        <input
          #sujet
          type="search"
          placeholder="Rechercher un sujet"
          aria-label="Rechercher un sujet"
        />
        <button class="bouton">Rechercher</button>
      </form>
    </header>

    <div class="filtres" role="group" aria-label="Filtrer par statut">
      <button
        type="button"
        [attr.aria-pressed]="!statut()"
        (click)="filtrer(null); sujet.value = ''"
      >
        Tous
      </button>
      @for (s of statuts; track s) {
        <button
          type="button"
          [attr.aria-pressed]="statut() === s"
          (click)="filtrer(s); sujet.value = ''"
        >
          {{ libelle(s) }}
        </button>
      }
    </div>

    @if (page(); as p) {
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
                  <a [routerLink]="['/admin/stages', s.id]">{{ s.sujet }}</a>
                </td>
                <td>{{ s.etudiantNom }}</td>
                <td>{{ s.entrepriseNom }}</td>
                <td>{{ s.encadrantNom ?? 'Aucun' }}</td>
                <td class="date">
                  {{ s.dateDebut | date: 'dd/MM/yy' }} au {{ s.dateFin | date: 'dd/MM/yy' }}
                </td>
                <td><app-statut [code]="s.statut" /></td>
                <td class="actions">
                  @if (s.statut === 'PROPOSE' || s.statut === 'EN_COURS') {
                    <button type="button" class="lien" (click)="aAffecter.set(s)">
                      {{ s.encadrantId ? 'Changer d’encadrant' : 'Affecter' }}
                    </button>
                  }
                  @if (s.statut !== 'VALIDE' && s.statut !== 'ANNULE') {
                    <button type="button" class="lien danger" (click)="annuler(s)">Annuler</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr>
                <td colspan="7" class="vide">Aucun stage ne correspond à cette recherche.</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      @if (p.totalPages > 1) {
        <nav class="pagination" aria-label="Pagination">
          <button type="button" class="bouton" [disabled]="p.first" (click)="charger(p.number - 1)">
            Précédent
          </button>
          <span>Page {{ p.number + 1 }} sur {{ p.totalPages }}</span>
          <button type="button" class="bouton" [disabled]="p.last" (click)="charger(p.number + 1)">
            Suivant
          </button>
        </nav>
      }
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
  protected readonly libelle = libelle;
  protected readonly statuts: StatutStage[] = [
    'PROPOSE',
    'EN_COURS',
    'TERMINE',
    'VALIDE',
    'ANNULE',
  ];
  protected readonly statut = signal<StatutStage | null>(null);
  protected readonly page = signal<PageResultat<Stage> | null>(null);
  protected readonly aAffecter = signal<Stage | null>(null);
  private motCle = '';

  constructor() {
    this.charger(0);
  }

  protected chercher(sujet: string): void {
    this.motCle = sujet.trim();
    this.statut.set(null);
    this.charger(0);
  }

  protected filtrer(statut: StatutStage | null): void {
    this.motCle = '';
    this.statut.set(statut);
    this.charger(0);
  }

  protected charger(numero: number): void {
    this.actions.charger(this.api.rechercherStages(this.motCle, this.statut(), numero), (r) => {
      // La dernière ligne d'une page peut disparaître après un changement de statut.
      if (!r.content.length && numero > 0) this.charger(numero - 1);
      else this.page.set(r);
    });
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
