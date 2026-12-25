import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { Actions } from '../core/actions';
import { Api, Ressource } from '../core/api';
import { Champ, Modale } from '../partage/composants';

type Type = 'etudiants' | 'enseignants' | 'entreprises';
type Fiche = { id: number } & Record<string, string | number | boolean | null>;

interface DefinitionChamp {
  cle: string;
  texte: string;
  max: number;
  requis?: boolean;
  email?: boolean;
  /** Jamais relu depuis le serveur : obligatoire à la création, facultatif ensuite. */
  motDePasse?: boolean;
}

interface Definition {
  titre: string;
  ajouter: string;
  nom: (f: Fiche) => string;
  champs: DefinitionChamp[];
}

const personne: DefinitionChamp[] = [
  { cle: 'nom', texte: 'Nom', max: 50, requis: true },
  { cle: 'prenom', texte: 'Prénom', max: 50, requis: true },
  { cle: 'email', texte: 'Email', max: 100, requis: true, email: true },
];
const acces: DefinitionChamp = {
  cle: 'motDePasse',
  texte: 'Mot de passe',
  max: 72,
  motDePasse: true,
};

/** Champs et limites repris des DTO d'écriture du serveur. */
const DEFINITIONS: Record<Type, Definition> = {
  etudiants: {
    titre: 'Étudiants',
    ajouter: 'Ajouter un étudiant',
    nom: (f) => `${f['prenom']} ${f['nom']}`,
    champs: [
      ...personne,
      { cle: 'matricule', texte: 'Matricule', max: 20, requis: true },
      { cle: 'niveau', texte: 'Niveau', max: 50 },
      acces,
    ],
  },
  enseignants: {
    titre: 'Enseignants',
    ajouter: 'Ajouter un enseignant',
    nom: (f) => `${f['prenom']} ${f['nom']}`,
    champs: [
      ...personne,
      { cle: 'grade', texte: 'Grade', max: 50 },
      { cle: 'departement', texte: 'Département', max: 50 },
      acces,
    ],
  },
  entreprises: {
    titre: 'Entreprises',
    ajouter: 'Ajouter une entreprise',
    nom: (f) => String(f['raisonSociale']),
    champs: [
      { cle: 'raisonSociale', texte: 'Raison sociale', max: 100, requis: true },
      { cle: 'secteurActivite', texte: 'Secteur d’activité', max: 50 },
      { cle: 'adresse', texte: 'Adresse', max: 150 },
      { cle: 'telephone', texte: 'Téléphone', max: 20 },
      { cle: 'emailContact', texte: 'Email de contact', max: 100, email: true },
    ],
  },
};

/** Liste, ajout, modification et suppression, communs aux trois référentiels. */
@Component({
  imports: [ReactiveFormsModule, Champ, Modale],
  template: `
    <header class="page">
      <h1>{{ definition().titre }}</h1>
      <button type="button" class="bouton principal" (click)="ouvrir(null)">
        {{ definition().ajouter }}
      </button>
    </header>

    <input
      class="filtre"
      type="search"
      placeholder="Filtrer la liste"
      aria-label="Filtrer la liste"
      [value]="filtre()"
      (input)="filtre.set($any($event.target).value)"
    />

    @if (fiches(); as liste) {
      <div class="tableau">
        <table>
          <thead>
            <tr>
              @for (c of definition().champs; track c.cle) {
                <th>{{ c.motDePasse ? 'Accès' : c.texte }}</th>
              }
              <th><span class="masque">Actions</span></th>
            </tr>
          </thead>
          <tbody>
            @for (f of visibles(); track f.id) {
              <tr>
                @for (c of definition().champs; track c.cle) {
                  <td>
                    @if (c.motDePasse) {
                      <span class="statut" [attr.data-statut]="f['accesActif'] ? 'VALIDE' : null">{{
                        f['accesActif'] ? 'Actif' : 'Sans mot de passe'
                      }}</span>
                    } @else {
                      {{ f[c.cle] }}
                    }
                  </td>
                }
                <td class="actions">
                  <button type="button" class="lien" (click)="ouvrir(f)">Modifier</button>
                  <button type="button" class="lien danger" (click)="supprimer(f)">
                    Supprimer
                  </button>
                </td>
              </tr>
            } @empty {
              <tr>
                <td class="vide" [attr.colspan]="definition().champs.length + 1">
                  {{ liste.length ? 'Aucun résultat pour ce filtre.' : 'La liste est vide.' }}
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }

    @if (formulaire(); as form) {
      <app-modale
        [titre]="edite() ? 'Modifier la fiche' : definition().ajouter"
        (fermer)="formulaire.set(null)"
      >
        <form [formGroup]="form" (ngSubmit)="enregistrer(form)" class="grille" novalidate>
          @for (c of definition().champs; track c.cle) {
            <app-champ
              [pour]="c.cle"
              [texte]="c.motDePasse && edite() ? 'Nouveau mot de passe' : c.texte"
              [controle]="form.get(c.cle)"
              [requis]="!!c.requis || (!!c.motDePasse && !edite())"
            >
              <input
                [id]="c.cle"
                [formControlName]="c.cle"
                [type]="c.motDePasse ? 'password' : c.email ? 'email' : 'text'"
                [attr.autocomplete]="c.motDePasse ? 'new-password' : null"
              />
              @if (c.motDePasse) {
                <p class="note">
                  Au moins 8 caractères.
                  {{ edite() ? 'Laissez vide pour garder l’actuel.' : 'À remettre à la personne.' }}
                </p>
              }
            </app-champ>
          }
          <div class="boutons">
            <button type="button" class="bouton" (click)="formulaire.set(null)">Fermer</button>
            <button class="bouton principal" [disabled]="actions.occupe()">Enregistrer</button>
          </div>
        </form>
      </app-modale>
    }
  `,
})
export class Referentiel {
  readonly type = input.required<Type>();
  private readonly api = inject(Api);
  protected readonly actions = inject(Actions);

  protected readonly definition = computed(() => DEFINITIONS[this.type()]);
  protected readonly fiches = signal<Fiche[] | null>(null);
  protected readonly filtre = signal('');
  protected readonly edite = signal<Fiche | null>(null);
  protected readonly formulaire = signal<FormGroup | null>(null);

  protected readonly visibles = computed(() => {
    const mot = this.filtre().trim().toLowerCase();
    return (this.fiches() ?? []).filter((f) =>
      this.definition().champs.some((c) =>
        String(f[c.cle] ?? '')
          .toLowerCase()
          .includes(mot),
      ),
    );
  });

  constructor() {
    // Le même composant sert aux trois listes : il repart de zéro quand la route change.
    effect(() => {
      this.type();
      this.fiches.set(null);
      this.filtre.set('');
      this.formulaire.set(null);
      this.charger();
    });
  }

  private ressource(): Ressource<Fiche> {
    return this.api[this.type()] as unknown as Ressource<Fiche>;
  }

  private charger(): void {
    const type = this.type();
    this.actions.charger(this.ressource().lister(), (r) => {
      if (type === this.type()) this.fiches.set(r);
    });
  }

  protected ouvrir(fiche: Fiche | null): void {
    const controles: Record<string, FormControl<string>> = {};
    for (const c of this.definition().champs) {
      const regles = [Validators.maxLength(c.max)];
      if (c.motDePasse) regles.push(Validators.minLength(8));
      if (c.requis || (c.motDePasse && !fiche)) regles.push(Validators.required);
      if (c.email) regles.push(Validators.email);
      controles[c.cle] = new FormControl(String(fiche?.[c.cle] ?? ''), {
        nonNullable: true,
        validators: regles,
      });
    }
    this.edite.set(fiche);
    this.formulaire.set(new FormGroup(controles));
  }

  protected enregistrer(form: FormGroup): void {
    form.markAllAsTouched();
    if (form.invalid) return;
    const saisie = Object.fromEntries(
      Object.entries(form.getRawValue()).map(([cle, v]) => [
        cle,
        (cle === 'motDePasse' ? String(v) : String(v).trim()) || null,
      ]),
    );
    const fiche = this.edite();
    const appel: Observable<Fiche> = fiche
      ? this.ressource().modifier(fiche.id, saisie)
      : this.ressource().ajouter(saisie);
    this.actions.executer(
      appel,
      fiche ? 'Modifications enregistrées.' : 'Fiche ajoutée.',
      () => {
        this.formulaire.set(null);
        this.charger();
      },
      form,
    );
  }

  protected supprimer(fiche: Fiche): void {
    this.actions.confirmer({
      titre: 'Supprimer cette fiche ?',
      texte: `« ${this.definition().nom(fiche)} » sera supprimé définitivement. Une fiche liée à un stage ne peut pas l’être.`,
      bouton: 'Supprimer',
      accepter: () =>
        this.actions.executer(this.ressource().supprimer(fiche.id), 'Fiche supprimée.', () =>
          this.charger(),
        ),
    });
  }
}
