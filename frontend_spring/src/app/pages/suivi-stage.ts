import { DatePipe } from '@angular/common';
import {
  Component,
  computed,
  effect,
  inject,
  input,
  numberAttribute,
  output,
  signal,
} from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable, forkJoin } from 'rxjs';
import { Actions } from '../core/actions';
import { Api } from '../core/api';
import {
  Declaration,
  Etape,
  Livrable,
  ModeReunion,
  Observation,
  Reunion,
  Stage,
  TypeObservation,
  libelle,
} from '../core/modeles';
import {
  Champ,
  EtatErreur,
  EtatVide,
  Modale,
  Parcours,
  Squelette,
  Statut,
} from '../partage/composants';
import { Icone } from '../partage/icones';
import { FormulaireStage } from './formulaire-stage';

interface Dossier {
  stage: Stage;
  etapes: Etape[];
  declarations: Declaration[];
  livrables: Livrable[];
  reunions: Reunion[];
  observations: Observation[];
}

type Fenetre =
  | { type: 'proposition' | 'avancement' | 'livrable' | 'observation' }
  | { type: 'decision'; etape: Etape; decision: 'validation' | 'revision' }
  | { type: 'reunion'; reunion: Reunion | null }
  | { type: 'compte-rendu'; reunion: Reunion };

/** Dossier complet d'un stage ; les actions proposées dépendent du mode. */
@Component({
  selector: 'app-suivi-stage',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    Champ,
    Modale,
    Parcours,
    Statut,
    FormulaireStage,
    Icone,
    EtatVide,
    EtatErreur,
    Squelette,
  ],
  templateUrl: './suivi-stage.html',
})
export class SuiviStage {
  readonly id = input.required({ transform: numberAttribute });
  readonly mode = input.required<'admin' | 'etudiant' | 'encadrant'>();
  readonly change = output<void>();

  private readonly api = inject(Api);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly router = inject(Router, { optional: true });
  protected readonly actions = inject(Actions);
  protected readonly libelle = libelle;

  protected readonly dossier = signal<Dossier | null>(null);
  protected readonly erreur = signal(false);
  protected readonly fenetre = signal<Fenetre | null>(null);

  protected readonly lienRetour = computed(() => {
    if (!this.router) return null;
    const mode = this.mode();
    if (mode === 'admin') return { route: '/admin/stages', texte: 'Retour aux stages' };
    if (mode === 'encadrant') return { route: '/encadrant', texte: 'Retour à mes stagiaires' };
    if (this.router.url.startsWith('/etudiant/stages/')) {
      return { route: '/etudiant', texte: 'Retour à mon espace' };
    }
    return null;
  });

  protected readonly avancement = computed(() =>
    Math.max(0, ...(this.dossier()?.declarations ?? []).map((d) => d.pourcentageAvancement)),
  );
  protected readonly enCours = computed(() => this.dossier()?.stage.statut === 'EN_COURS');
  /** Première étape non validée : la seule sur laquelle on peut agir. */
  protected readonly etapeCourante = computed(() =>
    this.dossier()?.etapes.find((e) => e.statut !== 'VALIDEE'),
  );
  protected readonly etapesOuvertes = computed(() =>
    (this.dossier()?.etapes ?? []).filter((e) => e.statut !== 'VALIDEE'),
  );
  protected readonly commentaires = computed(() =>
    (this.dossier()?.etapes ?? []).filter((e) => e.commentaireEncadrant),
  );

  protected readonly formAvancement = this.fb.group({
    pourcentageAvancement: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    description: ['', [Validators.required, Validators.maxLength(1000)]],
  });
  protected readonly formLivrable = this.fb.group({
    titre: ['', [Validators.required, Validators.maxLength(100)]],
    lien: [
      '',
      [Validators.required, Validators.maxLength(500), Validators.pattern(/^https?:\/\/.+/)],
    ],
    etapeId: [''],
    description: ['', Validators.maxLength(500)],
  });
  protected readonly formReunion = this.fb.group({
    dateReunion: ['', Validators.required],
    modeReunion: ['PRESENTIEL' as ModeReunion],
    lieuOuLien: ['', Validators.maxLength(200)],
    ordreDuJour: ['', [Validators.required, Validators.maxLength(500)]],
  });
  protected readonly formObservation = this.fb.group({
    typeObservation: ['OBSERVATION' as TypeObservation],
    reunionId: [''],
    contenu: ['', [Validators.required, Validators.maxLength(2000)]],
  });
  protected readonly formTexte = this.fb.group({ texte: [''] });

  constructor() {
    effect(() => {
      this.id();
      this.charger();
    });
  }

  protected revenir(): void {
    const lien = this.lienRetour();
    if (lien) this.router?.navigate([lien.route]);
  }

  protected charger(): void {
    const id = this.id();
    this.erreur.set(false);
    this.actions.charger(
      forkJoin({
        stage: this.api.stage(id),
        etapes: this.api.etapes(id),
        declarations: this.api.declarations(id),
        livrables: this.api.livrables(id),
        reunions: this.api.reunions(id),
        observations: this.api.observations(id),
      }),
      (r) => this.dossier.set(r),
      () => this.erreur.set(true),
    );
  }

  /** Exécute une action, ferme la fenêtre et recharge le dossier. */
  private agir(
    source: Observable<unknown>,
    succes: string,
    form?: Parameters<Actions['executer']>[3],
  ) {
    this.actions.executer(source, succes, () => this.terminer(), form);
  }

  protected terminer(): void {
    this.fenetre.set(null);
    this.charger();
    this.change.emit();
  }

  protected estPassee(reunion: Reunion): boolean {
    return new Date(reunion.dateReunion) <= new Date();
  }

  // --- Étudiant ---
  protected retirer(): void {
    this.actions.confirmer({
      titre: 'Retirer cette proposition ?',
      texte: 'Le stage sera annulé. Vous pourrez ensuite en proposer un autre.',
      bouton: 'Retirer la proposition',
      accepter: () => this.agir(this.api.retirerProposition(this.id()), 'Proposition retirée.'),
    });
  }

  protected soumettre(etape: Etape): void {
    this.agir(this.api.soumettreEtape(etape.id), 'Étape soumise à votre encadrant.');
  }

  protected ouvrirAvancement(): void {
    this.formAvancement.reset({ pourcentageAvancement: this.avancement(), description: '' });
    this.fenetre.set({ type: 'avancement' });
  }

  protected declarer(): void {
    const form = this.formAvancement;
    form.markAllAsTouched();
    if (form.invalid) return;
    this.agir(this.api.declarer(this.id(), form.getRawValue()), 'Avancement enregistré.', form);
  }

  protected ouvrirLivrable(): void {
    this.formLivrable.reset({
      titre: '',
      lien: '',
      etapeId: String(this.etapeCourante()?.id ?? ''),
      description: '',
    });
    this.fenetre.set({ type: 'livrable' });
  }

  protected deposer(): void {
    const form = this.formLivrable;
    form.markAllAsTouched();
    if (form.invalid) return;
    const v = form.getRawValue();
    this.agir(
      this.api.deposerLivrable(this.id(), {
        titre: v.titre,
        lien: v.lien,
        description: v.description.trim() || null,
        etapeId: Number(v.etapeId) || null,
      }),
      'Livrable déposé.',
      form,
    );
  }

  /** Le serveur protège les livrables d'une étape déjà validée. */
  protected supprimable(livrable: Livrable): boolean {
    return !livrable.etapeId || this.etapesOuvertes().some((e) => e.id === livrable.etapeId);
  }

  protected supprimerLivrable(livrable: Livrable): void {
    this.actions.confirmer({
      titre: 'Supprimer ce livrable ?',
      texte: `Le lien « ${livrable.titre} » sera retiré du dossier.`,
      bouton: 'Supprimer',
      accepter: () => this.agir(this.api.supprimerLivrable(livrable.id), 'Livrable supprimé.'),
    });
  }

  // --- Encadrant ---
  protected ouvrirDecision(etape: Etape, decision: 'validation' | 'revision'): void {
    this.preparerTexte(500, decision === 'revision');
    this.fenetre.set({ type: 'decision', etape, decision });
  }

  protected decider(etape: Etape, decision: 'validation' | 'revision'): void {
    const texte = this.lireTexte();
    if (texte === undefined) return;
    this.agir(
      this.api.deciderEtape(etape.id, decision, texte || null),
      decision === 'validation' ? 'Étape validée.' : 'Révision demandée à l’étudiant.',
    );
  }

  protected valider(): void {
    this.agir(this.api.validerStage(this.id()), 'Stage validé.');
  }

  protected ouvrirReunion(reunion: Reunion | null): void {
    this.formReunion.reset({
      dateReunion: reunion?.dateReunion.slice(0, 16) ?? '',
      modeReunion: reunion?.modeReunion ?? 'PRESENTIEL',
      lieuOuLien: reunion?.lieuOuLien ?? '',
      ordreDuJour: reunion?.ordreDuJour ?? '',
    });
    this.fenetre.set({ type: 'reunion', reunion });
  }

  protected enregistrerReunion(reunion: Reunion | null): void {
    const form = this.formReunion;
    form.markAllAsTouched();
    if (form.invalid) return;
    const v = form.getRawValue();
    const saisie = { ...v, lieuOuLien: v.lieuOuLien.trim() || null };
    this.agir(
      reunion
        ? this.api.modifierReunion(reunion.id, saisie)
        : this.api.planifierReunion(this.id(), saisie),
      reunion ? 'Réunion modifiée.' : 'Réunion planifiée.',
      form,
    );
  }

  protected ouvrirCompteRendu(reunion: Reunion): void {
    this.preparerTexte(2000, true);
    this.fenetre.set({ type: 'compte-rendu', reunion });
  }

  protected enregistrerCompteRendu(reunion: Reunion): void {
    const texte = this.lireTexte();
    if (!texte) return;
    this.agir(this.api.enregistrerCompteRendu(reunion.id, texte), 'Compte rendu enregistré.');
  }

  protected annulerReunion(reunion: Reunion): void {
    this.actions.confirmer({
      titre: 'Annuler cette réunion ?',
      texte: 'Elle restera visible dans le dossier avec le statut « Annulée ».',
      bouton: 'Annuler la réunion',
      accepter: () => this.agir(this.api.annulerReunion(reunion.id), 'Réunion annulée.'),
    });
  }

  protected ouvrirObservation(): void {
    this.formObservation.reset({ typeObservation: 'OBSERVATION', reunionId: '', contenu: '' });
    this.fenetre.set({ type: 'observation' });
  }

  protected observer(): void {
    const form = this.formObservation;
    form.markAllAsTouched();
    if (form.invalid) return;
    const v = form.getRawValue();
    this.agir(
      this.api.ajouterObservation(this.id(), {
        ...v,
        reunionId: Number(v.reunionId) || null,
      }),
      'Retour envoyé à l’étudiant.',
      form,
    );
  }

  private preparerTexte(max: number, requis: boolean): void {
    const controle = this.formTexte.controls.texte;
    controle.setValidators([Validators.maxLength(max), ...(requis ? [Validators.required] : [])]);
    controle.reset('');
  }

  private lireTexte(): string | undefined {
    this.formTexte.markAllAsTouched();
    return this.formTexte.valid ? this.formTexte.getRawValue().texte.trim() : undefined;
  }
}
