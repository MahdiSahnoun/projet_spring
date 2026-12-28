import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable, forkJoin } from 'rxjs';
import { Actions } from '../core/actions';
import { Api, Ressource } from '../core/api';
import { Stage } from '../core/modeles';
import { Champ, EtatErreur, EtatVide, Modale, Squelette } from '../partage/composants';
import { Icone, NomIcone } from '../partage/icones';
import { Affectation } from './affectation';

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
  icone: NomIcone;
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
    icone: 'etudiant',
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
    icone: 'enseignant',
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
    icone: 'entreprise',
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
  imports: [ReactiveFormsModule, Champ, Modale, Icone, EtatVide, EtatErreur, Squelette, Affectation],
  template: `
    <header class="page">
      <h1>{{ definition().titre }}</h1>
      <button type="button" class="bouton principal" (click)="ouvrir(null)">
        <app-icone nom="plus" [taille]="18" />
        <span>{{ definition().ajouter }}</span>
      </button>
    </header>

    <div class="barre-outils">
      <div class="champ-recherche">
        <app-icone class="icone-debut" nom="recherche" [taille]="16" />
        <input
          type="search"
          placeholder="Filtrer la liste"
          aria-label="Filtrer la liste"
          [value]="filtre()"
          (input)="filtre.set($any($event.target).value)"
        />
        @if (filtre()) {
          <button
            type="button"
            class="effacer"
            aria-label="Effacer le filtre"
            (click)="filtre.set('')"
          >
            <app-icone nom="fermer" [taille]="15" />
          </button>
        }
      </div>
      @if (fiches(); as liste) {
        <span class="compteur">
          @if (filtre().trim()) {
            {{ visibles().length }} sur {{ liste.length }}
          } @else {
            {{ liste.length }} {{ liste.length > 1 ? 'fiches' : 'fiche' }}
          }
        </span>
      }
    </div>

    @if (erreur()) {
      <app-etat-erreur (reessayer)="charger()" />
    } @else if (fiches(); as liste) {
      <div class="tableau">
        <table>
          <thead>
            <tr>
              @for (c of colonnes(); track c.cle) {
                <th>{{ c.texte }}</th>
              }
              @if (type() === 'etudiants') {
                <th>Encadrant</th>
              }
              <th class="actions"><span class="masque">Actions</span></th>
            </tr>
          </thead>
          <tbody>
            @for (f of visibles(); track f.id) {
              <tr>
                @for (c of colonnes(); track c.cle) {
                  <td>{{ f[c.cle] }}</td>
                }
                @if (type() === 'etudiants') {
                  <td>
                    @if (stageParEtudiant()[f.id]; as stage) {
                      @if (stage.encadrantNom) {
                        <span class="statut" data-statut="EN_COURS">{{ stage.encadrantNom }}</span>
                      } @else {
                        <span class="statut" data-statut="PROPOSE">Non affecté</span>
                      }
                    } @else {
                      <span class="cellule-secondaire">Aucun stage actif</span>
                    }
                  </td>
                }
                <td class="actions">
                  @if (type() === 'etudiants') {
                    @if (stageParEtudiant()[f.id]; as stage) {
                      @if (!stage.encadrantId) {
                        <button type="button" class="lien" (click)="aAffecter.set(stage)">
                          <app-icone nom="utilisateurs" [taille]="15" />
                          <span>Affecter</span>
                        </button>
                      }
                    } @else {
                      <button
                        type="button"
                        class="lien"
                        style="opacity: 0.55;"
                        title="L’étudiant doit d’abord proposer un stage"
                        (click)="actions.annoncer('Cet étudiant n’a pas encore proposé de stage.', true)"
                      >
                        <app-icone nom="utilisateurs" [taille]="15" />
                        <span>Affecter</span>
                      </button>
                    }
                  }
                  <button type="button" class="lien" (click)="ouvrir(f)">
                    <app-icone nom="modifier" [taille]="15" />
                    <span>Modifier</span>
                  </button>
                  <button type="button" class="lien danger" (click)="supprimer(f)">
                    <app-icone nom="supprimer" [taille]="15" />
                    <span>Supprimer</span>
                  </button>
                </td>
              </tr>
            } @empty {
              <tr>
                <td [attr.colspan]="colonnes().length + (type() === 'etudiants' ? 2 : 1)">
                  @if (liste.length) {
                    <app-etat-vide
                      icone="recherche"
                      titre="Aucun résultat"
                      texte="Aucune fiche ne correspond à votre filtre actuel."
                      action="Effacer le filtre"
                      (cliquer)="filtre.set('')"
                    />
                  } @else {
                    <app-etat-vide
                      [icone]="definition().icone"
                      titre="La liste est vide"
                      texte="Commencez par créer une première fiche."
                      [action]="definition().ajouter"
                      (cliquer)="ouvrir(null)"
                    />
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <app-squelette variante="tableau" [lignes]="5" />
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
                [attr.autocapitalize]="c.email ? 'none' : null"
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

    @if (aAffecter(); as stage) {
      <app-affectation
        [stage]="stage"
        (fermer)="aAffecter.set(null)"
        (affecte)="aAffecter.set(null); charger()"
      />
    }
  `,
})
export class Referentiel {
  readonly type = input.required<Type>();
  private readonly api = inject(Api);
  protected readonly actions = inject(Actions);

  protected readonly definition = computed(() => DEFINITIONS[this.type()]);
  protected readonly colonnes = computed(() =>
    this.definition().champs.filter((c) => !c.motDePasse),
  );
  protected readonly fiches = signal<Fiche[] | null>(null);
  protected readonly stagesActifs = signal<Stage[]>([]);
  protected readonly stageParEtudiant = computed<Record<number, Stage>>(() =>
    Object.fromEntries(this.stagesActifs().map((s) => [s.etudiantId, s])),
  );
  protected readonly aAffecter = signal<Stage | null>(null);
  protected readonly filtre = signal('');
  protected readonly edite = signal<Fiche | null>(null);
  protected readonly formulaire = signal<FormGroup | null>(null);
  protected readonly erreur = signal(false);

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
      this.stagesActifs.set([]);
      this.aAffecter.set(null);
      this.filtre.set('');
      this.formulaire.set(null);
      this.charger();
    });
  }

  private ressource(): Ressource<Fiche> {
    return this.api[this.type()] as unknown as Ressource<Fiche>;
  }

  protected charger(): void {
    const type = this.type();
    this.erreur.set(false);
    this.actions.charger(
      this.ressource().lister(),
      (r) => {
        if (type === this.type()) this.fiches.set(r);
      },
      () => {
        if (type === this.type()) this.erreur.set(true);
      },
    );
    if (type === 'etudiants') {
      this.actions.charger(
        forkJoin([
          this.api.rechercherStages('', 'PROPOSE', 0, 100),
          this.api.rechercherStages('', 'EN_COURS', 0, 100),
        ]),
        ([proposes, enCours]) => {
          if (type === this.type()) {
            this.stagesActifs.set([...proposes.content, ...enCours.content]);
          }
        },
      );
    }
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
    const detail =
      this.type() === 'entreprises'
        ? 'Une fiche liée à un stage ne peut pas l’être.'
        : 'Ses stages associés seront également supprimés.';
    this.actions.confirmer({
      titre: 'Supprimer cette fiche ?',
      texte: `« ${this.definition().nom(fiche)} » sera supprimé définitivement. ${detail}`,
      bouton: 'Supprimer',
      accepter: () =>
        this.actions.executer(this.ressource().supprimer(fiche.id), 'Fiche supprimée.', () =>
          this.charger(),
        ),
    });
  }
}
