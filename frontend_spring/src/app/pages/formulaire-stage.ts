import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import { Entreprise, Stage } from '../core/modeles';
import { Champ } from '../partage/composants';

export function periodeValide(groupe: AbstractControl): ValidationErrors | null {
  const { dateDebut, dateFin } = groupe.value;
  return dateDebut && dateFin && dateFin <= dateDebut ? { periode: true } : null;
}

/** Proposition d'un stage, ou modification d'une proposition existante. */
@Component({
  selector: 'app-formulaire-stage',
  imports: [ReactiveFormsModule, Champ],
  template: `
    <form [formGroup]="form" (ngSubmit)="envoyer()" class="grille" novalidate>
      <app-champ class="large" pour="sujet" texte="Sujet" [controle]="form.controls.sujet">
        <input id="sujet" formControlName="sujet" />
      </app-champ>
      <app-champ
        class="large"
        pour="entrepriseId"
        texte="Entreprise d’accueil"
        [controle]="form.controls.entrepriseId"
      >
        <select id="entrepriseId" formControlName="entrepriseId">
          <option value="">Choisir…</option>
          @for (e of entreprises(); track e.id) {
            <option [value]="e.id">{{ e.raisonSociale }}</option>
          }
        </select>
      </app-champ>
      <app-champ pour="dateDebut" texte="Date de début" [controle]="form.controls.dateDebut">
        <input id="dateDebut" type="date" formControlName="dateDebut" />
      </app-champ>
      <app-champ pour="dateFin" texte="Date de fin" [controle]="form.controls.dateFin">
        <input id="dateFin" type="date" formControlName="dateFin" />
      </app-champ>
      @if (form.hasError('periode')) {
        <p class="erreur-champ large" role="alert">La date de fin doit suivre la date de début.</p>
      }
      <app-champ
        class="large"
        pour="description"
        texte="Description"
        [requis]="false"
        [controle]="form.controls.description"
      >
        <textarea id="description" rows="4" formControlName="description"></textarea>
      </app-champ>
      <div class="boutons">
        <button class="bouton principal" [disabled]="actions.occupe()">
          {{ stage() ? 'Enregistrer' : 'Proposer ce stage' }}
        </button>
      </div>
    </form>
  `,
})
export class FormulaireStage implements OnInit {
  readonly stage = input<Stage | null>(null);
  readonly enregistre = output<void>();
  private readonly api = inject(Api);
  protected readonly actions = inject(Actions);
  protected readonly entreprises = signal<Entreprise[]>([]);

  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      sujet: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(150)]],
      entrepriseId: ['', Validators.required],
      dateDebut: ['', Validators.required],
      dateFin: ['', Validators.required],
      description: ['', Validators.maxLength(1000)],
    },
    { validators: periodeValide },
  );

  ngOnInit(): void {
    const s = this.stage();
    this.actions.charger(this.api.entreprises.lister(), (r) => {
      this.entreprises.set(r);
    });
    if (s) {
      this.form.setValue({
        sujet: s.sujet,
        entrepriseId: String(s.entrepriseId),
        dateDebut: s.dateDebut,
        dateFin: s.dateFin,
        description: s.description ?? '',
      });
    }
  }

  protected envoyer(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { entrepriseId, description, ...reste } = this.form.getRawValue();
    const saisie = { ...reste, description: description.trim() || null };
    const stage = this.stage();
    this.actions.executer(
      stage
        ? this.api.modifierProposition(stage.id, Number(entrepriseId), saisie)
        : this.api.proposerStage(Number(entrepriseId), saisie),
      stage ? 'Proposition modifiée.' : 'Proposition envoyée à l’administration.',
      () => this.enregistre.emit(),
      this.form,
    );
  }
}
