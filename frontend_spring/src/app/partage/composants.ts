import {
  Component,
  ElementRef,
  afterNextRender,
  computed,
  input,
  output,
  viewChild,
} from '@angular/core';
import { AbstractControl } from '@angular/forms';
import { Etape, libelle } from '../core/modeles';
import { Icone, NomIcone } from './icones';

@Component({
  selector: 'app-statut',
  template: `<span class="statut" [attr.data-statut]="code()">{{ texte() }}</span>`,
})
export class Statut {
  readonly code = input.required<string>();
  protected readonly texte = computed(() => libelle(this.code()));
}

/** Libellé, champ projeté et message d'erreur. */
@Component({
  selector: 'app-champ',
  template: `
    <label [attr.for]="pour()">
      {{ texte() }}
      @if (!requis()) {
        <span class="facultatif">facultatif</span>
      }
    </label>
    <ng-content />
    @if (erreur(); as message) {
      <p class="erreur-champ" role="alert">{{ message }}</p>
    }
  `,
  host: { class: 'champ' },
})
export class Champ {
  readonly pour = input.required<string>();
  readonly texte = input.required<string>();
  readonly controle = input.required<AbstractControl | null>();
  readonly requis = input(true);

  protected erreur(): string | null {
    const controle = this.controle();
    if (!controle?.touched || !controle.errors) return null;
    const e = controle.errors;
    if (e['serveur']) return e['serveur'];
    if (e['required']) return 'Ce champ est obligatoire.';
    if (e['email']) return 'Saisissez une adresse email valide.';
    if (e['minlength']) return `Au moins ${e['minlength'].requiredLength} caractères.`;
    if (e['maxlength']) return `Au plus ${e['maxlength'].requiredLength} caractères.`;
    if (e['pattern']) return 'Le lien doit commencer par http:// ou https://.';
    if (e['min'] || e['max']) return 'Saisissez une valeur entre 0 et 100.';
    return 'Valeur invalide.';
  }
}

/** Fenêtre modale fondée sur l'élément natif <dialog>, fermable via Échap ou clic extérieur. */
@Component({
  selector: 'app-modale',
  imports: [Icone],
  template: `
    <dialog
      #boite
      (cancel)="$event.preventDefault(); fermer.emit()"
      (click)="surClic($event)"
      [attr.aria-label]="titre()"
    >
      <header>
        <h2>{{ titre() }}</h2>
        <button type="button" class="fermer" aria-label="Fermer" (click)="fermer.emit()">
          <app-icone nom="fermer" [taille]="20" />
        </button>
      </header>
      <ng-content />
    </dialog>
  `,
})
export class Modale {
  readonly titre = input.required<string>();
  readonly fermer = output<void>();
  private readonly boite = viewChild.required<ElementRef<HTMLDialogElement>>('boite');

  constructor() {
    afterNextRender(() => this.boite().nativeElement.showModal());
  }

  protected surClic(event: MouseEvent): void {
    if (event.target === this.boite().nativeElement) {
      this.fermer.emit();
    }
  }
}

/** Les cinq étapes du stage, dans l'ordre de validation. */
@Component({
  selector: 'app-parcours',
  imports: [Icone],
  template: `
    <ol class="parcours">
      @for (etape of etapes(); track etape.id) {
        <li [attr.data-statut]="etape.statut" [class.courante]="etape.id === couranteId()">
          <span class="repere" aria-hidden="true">
            @if (etape.statut === 'VALIDEE') {
              <app-icone nom="verifier" [taille]="18" />
            } @else {
              {{ etape.ordre }}
            }
          </span>
          <span class="nom">{{ libelle(etape.typeEtape) }}</span>
          <span class="etat">{{ libelle(etape.statut) }}</span>
        </li>
      }
    </ol>
  `,
})
export class Parcours {
  readonly etapes = input.required<Etape[]>();
  protected readonly libelle = libelle;
  protected readonly couranteId = computed(
    () => this.etapes().find((e) => e.statut !== 'VALIDEE')?.id ?? null,
  );
}

/** État vide illustré avec action optionnelle. */
@Component({
  selector: 'app-etat-vide',
  imports: [Icone],
  template: `
    <div class="etat-vide">
      <span class="etat-vide-icone">
        <app-icone [nom]="icone()" [taille]="22" />
      </span>
      <strong>{{ titre() }}</strong>
      @if (texte()) {
        <p>{{ texte() }}</p>
      }
      @if (action()) {
        <button type="button" class="bouton" (click)="cliquer.emit()">{{ action() }}</button>
      }
    </div>
  `,
})
export class EtatVide {
  readonly icone = input<NomIcone>('dossier');
  readonly titre = input.required<string>();
  readonly texte = input('');
  readonly action = input('');
  readonly cliquer = output<void>();
}

/** État d'erreur avec bouton de reprise immédiate. */
@Component({
  selector: 'app-etat-erreur',
  imports: [Icone],
  template: `
    <div class="etat-erreur" role="alert">
      <span class="etat-erreur-icone">
        <app-icone nom="alerte" [taille]="22" />
      </span>
      <strong>{{ titre() }}</strong>
      <p>{{ texte() }}</p>
      <button type="button" class="bouton" (click)="reessayer.emit()">
        <app-icone nom="rafraichir" [taille]="16" />
        <span>Réessayer</span>
      </button>
    </div>
  `,
})
export class EtatErreur {
  readonly titre = input('Chargement impossible');
  readonly texte = input(
    'Les données n’ont pas pu être récupérées. Vérifiez la connexion au serveur et réessayez.',
  );
  readonly reessayer = output<void>();
}

/** Squelettes animés pendant les chargements API. */
@Component({
  selector: 'app-squelette',
  template: `
    <div role="status" aria-busy="true" aria-label="Chargement en cours">
      @switch (variante()) {
        @case ('kpi') {
          <div class="squelette-kpi">
            @for (i of [1, 2, 3, 4]; track i) {
              <div class="squelette-kpi-carte">
                <span class="squelette" style="height: 14px; width: 62%;"></span>
                <span class="squelette" style="height: 32px; width: 40%;"></span>
              </div>
            }
          </div>
        }
        @case ('tableau') {
          <div class="bloc squelette-pile">
            <span class="squelette" style="height: 18px; width: 100%;"></span>
            @for (i of rangees(); track i) {
              <span class="squelette" style="height: 40px; width: 100%;"></span>
            }
          </div>
        }
        @case ('cartes') {
          <div class="colonnes">
            @for (i of [1, 2, 3]; track i) {
              <div class="bloc squelette-pile">
                <span class="squelette" style="height: 20px; width: 52%;"></span>
                <span class="squelette" style="height: 14px; width: 100%;"></span>
                <span class="squelette" style="height: 14px; width: 88%;"></span>
                <span class="squelette" style="height: 14px; width: 72%;"></span>
              </div>
            }
          </div>
        }
        @case ('dossier') {
          <div class="bloc squelette-pile">
            <span class="squelette" style="height: 28px; width: 55%;"></span>
            <span class="squelette" style="height: 16px; width: 38%;"></span>
          </div>
          <div class="bloc squelette-pile">
            <span class="squelette" style="height: 18px; width: 28%;"></span>
            <span class="squelette" style="height: 68px; width: 100%;"></span>
          </div>
          <div class="colonnes deux">
            <div class="bloc squelette-pile">
              <span class="squelette" style="height: 18px; width: 40%;"></span>
              <span class="squelette" style="height: 54px; width: 100%;"></span>
            </div>
            <div class="bloc squelette-pile">
              <span class="squelette" style="height: 18px; width: 40%;"></span>
              <span class="squelette" style="height: 54px; width: 100%;"></span>
            </div>
          </div>
        }
      }
    </div>
  `,
})
export class Squelette {
  readonly variante = input<'kpi' | 'tableau' | 'cartes' | 'dossier'>('tableau');
  readonly lignes = input(5);
  protected readonly rangees = computed(() =>
    Array.from({ length: this.lignes() }, (_, index) => index),
  );
}
