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

/** Fenêtre modale fondée sur l'élément natif <dialog>. */
@Component({
  selector: 'app-modale',
  template: `
    <dialog #boite (cancel)="$event.preventDefault(); fermer.emit()" [attr.aria-label]="titre()">
      <header>
        <h2>{{ titre() }}</h2>
        <button type="button" class="fermer" aria-label="Fermer" (click)="fermer.emit()">×</button>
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
}

/** Les cinq étapes du stage, dans l'ordre de validation. */
@Component({
  selector: 'app-parcours',
  template: `
    <ol class="parcours">
      @for (etape of etapes(); track etape.id) {
        <li [attr.data-statut]="etape.statut">
          <span class="repere" aria-hidden="true">{{
            etape.statut === 'VALIDEE' ? '✓' : etape.ordre
          }}</span>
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
}
