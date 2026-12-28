import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { Observable } from 'rxjs';
import { ErreurApi } from './modeles';

export interface Message {
  texte: string;
  erreur: boolean;
}

export interface Confirmation {
  titre: string;
  texte: string;
  bouton: string;
  accepter: () => void;
}

/** Lance les appels à l'API et rend compte de leur résultat à l'utilisateur. */
@Injectable({ providedIn: 'root' })
export class Actions {
  readonly message = signal<Message | null>(null);
  readonly confirmation = signal<Confirmation | null>(null);
  readonly occupe = signal(false);
  private minuterie?: ReturnType<typeof setTimeout>;

  /** Lecture : seule une erreur est annoncée. */
  charger<T>(source: Observable<T>, suite: (resultat: T) => void, echec?: () => void): void {
    source.subscribe({
      next: suite,
      error: (erreur: HttpErrorResponse) => {
        this.annoncer(this.texteErreur(erreur), true);
        echec?.();
      },
    });
  }

  /** Écriture : bloque les boutons, annonce le succès et place les erreurs dans le formulaire. */
  executer<T>(
    source: Observable<T>,
    succes: string,
    suite: (resultat: T) => void,
    formulaire?: FormGroup,
  ): void {
    if (this.occupe()) return;
    this.occupe.set(true);
    source.subscribe({
      next: (resultat) => {
        this.occupe.set(false);
        this.annoncer(succes);
        suite(resultat);
      },
      error: (erreur: HttpErrorResponse) => {
        const champs = (erreur.error as ErreurApi | null)?.fieldErrors ?? {};
        for (const [nom, texte] of Object.entries(champs)) {
          const controle = formulaire?.get(nom);
          controle?.setErrors({ serveur: texte });
          controle?.markAsTouched();
        }
        this.occupe.set(false);
        this.annoncer(this.texteErreur(erreur), true);
      },
    });
  }

  confirmer(confirmation: Confirmation): void {
    this.confirmation.set(confirmation);
  }

  annoncer(texte: string, erreur = false): void {
    clearTimeout(this.minuterie);
    this.message.set({ texte, erreur });
    this.minuterie = setTimeout(() => this.message.set(null), erreur ? 8000 : 4500);
  }

  private texteErreur(erreur: HttpErrorResponse): string {
    if (erreur.status === 0 || erreur.status === 504) {
      return 'Impossible de joindre le serveur. Vérifiez que l’application Spring Boot est démarrée.';
    }
    return (
      (erreur.error as ErreurApi | null)?.message ?? `La requête a échoué (code ${erreur.status}).`
    );
  }
}
