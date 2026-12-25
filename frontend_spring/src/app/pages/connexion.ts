import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Actions } from '../core/actions';
import { ESPACES, Session } from '../core/session';
import { Champ } from '../partage/composants';

@Component({
  imports: [ReactiveFormsModule, Champ],
  template: `
    <section class="connexion">
      <header>
        <img src="favicon.svg" alt="" width="52" height="52" />
        <h1>Suivi des stages</h1>
        <p>Connectez-vous pour ouvrir votre espace.</p>
      </header>
      <form class="bloc" [formGroup]="form" (ngSubmit)="connecter()" novalidate>
        <app-champ pour="email" texte="Email" [controle]="form.controls.email">
          <input id="email" type="email" formControlName="email" autocomplete="username" />
        </app-champ>
        <app-champ pour="motDePasse" texte="Mot de passe" [controle]="form.controls.motDePasse">
          <input
            id="motDePasse"
            type="password"
            formControlName="motDePasse"
            autocomplete="current-password"
          />
        </app-champ>
        <button class="bouton principal" [disabled]="actions.occupe()">Se connecter</button>
        <p class="aide">
          Votre compte est créé par l’administrateur, qui vous remet votre mot de passe.
        </p>
      </form>
    </section>
  `,
})
export class Connexion {
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  protected readonly actions = inject(Actions);
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
  });

  protected connecter(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { email, motDePasse } = this.form.getRawValue();
    this.actions.executer(
      this.session.connecter(email.trim(), motDePasse),
      'Vous êtes connecté.',
      (compte) => this.router.navigate([ESPACES[compte.role]]),
    );
  }
}
