import { Component, inject, input, output, signal } from '@angular/core';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Enseignant, Stage } from '../core/modeles';
import { Modale } from '../partage/composants';

@Component({
  selector: 'app-affectation',
  imports: [Modale],
  template: `
    <app-modale titre="Affecter un encadrant" (fermer)="fermer.emit()">
      <p>
        <strong>{{ stage().sujet }}</strong><br />{{ stage().etudiantNom }},
        {{ stage().entrepriseNom }}
      </p>
      <div class="champ">
        <label for="encadrant">Encadrant</label>
        <select id="encadrant" #choix>
          <option value="">Choisir…</option>
          @for (x of enseignants(); track x.id) {
            <option [value]="x.id" [selected]="x.id === stage().encadrantId">
              {{ x.prenom }} {{ x.nom }}{{ x.departement ? ' (' + x.departement + ')' : '' }}
            </option>
          }
        </select>
      </div>
      <div class="boutons">
        <button type="button" class="bouton" (click)="fermer.emit()">Fermer</button>
        <button
          type="button"
          class="bouton principal"
          [disabled]="actions.occupe()"
          (click)="affecter(choix.value)"
        >
          Affecter
        </button>
      </div>
    </app-modale>
  `,
})
export class Affectation {
  readonly stage = input.required<Stage>();
  readonly fermer = output<void>();
  readonly affecte = output<void>();
  private readonly api = inject(Api);
  protected readonly actions = inject(Actions);
  protected readonly enseignants = signal<Enseignant[]>([]);

  constructor() {
    this.actions.charger(this.api.enseignants.lister(), (r) => this.enseignants.set(r));
  }

  protected affecter(valeur: string): void {
    if (!valeur) {
      this.actions.annoncer('Choisissez un encadrant.', true);
      return;
    }
    this.actions.executer(
      this.api.affecterEncadrant(this.stage().id, Number(valeur)),
      'Encadrant affecté.',
      () => this.affecte.emit(),
    );
  }
}
