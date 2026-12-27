import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Actions } from '../core/actions';
import { ESPACES, Session } from '../core/session';
import { Champ } from '../partage/composants';
import { Icone } from '../partage/icones';

@Component({
  imports: [ReactiveFormsModule, Champ, Icone],
  template: `
    <div class="connexion-ecran">
      <div class="connexion-carte">
        <aside class="connexion-visuel" aria-hidden="true">
          <div class="connexion-visuel-corps">
            <h2>Suivi de <span>Stage</span></h2>
            <p>Organisez votre stage, suivez votre progression et atteignez vos objectifs !</p>
            <div class="connexion-barre"></div>
          </div>

          <svg class="connexion-illustration" viewBox="0 0 420 270" fill="none">
            <ellipse cx="210" cy="252" rx="185" ry="12" fill="#071915" fill-opacity="0.55" />

            <!-- Plante + livres empilés + tasse -->
            <path d="M56 178c-10-16-6-32 4-38 8 10 8 26-4 38Z" fill="#25a681" />
            <path d="M64 178c4-18 18-26 26-22-2 12-12 22-26 22Z" fill="#18785d" />
            <rect x="36" y="178" width="68" height="16" rx="5" fill="#f0b64a" />
            <rect x="40" y="196" width="64" height="16" rx="5" fill="#25a681" />
            <rect x="36" y="214" width="68" height="16" rx="5" fill="#163c32" />
            <path d="M114 185c-2-5 2-9 0-14" stroke="#f0b64a" stroke-width="2" stroke-linecap="round" />
            <path d="M123 185c-2-5 2-9 0-14" stroke="#f0b64a" stroke-width="2" stroke-linecap="round" />
            <rect x="106" y="192" width="26" height="34" rx="8" fill="#ffffff" />
            <path d="M132 200h5a5 5 0 0 1 0 10h-5" stroke="#ffffff" stroke-width="3" />

            <!-- Presse-papiers checklist -->
            <g transform="rotate(6 250 110)">
              <rect x="208" y="34" width="84" height="106" rx="14" fill="#ffffff" />
              <rect x="234" y="26" width="32" height="14" rx="7" fill="#0e6650" />
              <circle cx="228" cy="64" r="9" fill="#def0e7" />
              <path d="m224 64 3 3 5-6" stroke="#0e6650" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" />
              <rect x="244" y="61" width="34" height="6" rx="3" fill="#dbe2dd" />
              <circle cx="228" cy="88" r="9" fill="#def0e7" />
              <path d="m224 88 3 3 5-6" stroke="#0e6650" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" />
              <rect x="244" y="85" width="30" height="6" rx="3" fill="#dbe2dd" />
              <circle cx="228" cy="112" r="9" fill="#fdf0d3" />
              <path d="m224 112 3 3 5-6" stroke="#b57a0e" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" />
              <rect x="244" y="109" width="34" height="6" rx="3" fill="#dbe2dd" />
            </g>

            <!-- Calendrier + horloge -->
            <g transform="rotate(8 338 118)">
              <rect x="306" y="76" width="66" height="62" rx="12" fill="#ffffff" />
              <path d="M306 88a12 12 0 0 1 12-12h42a12 12 0 0 1 12 12v8H306v-8Z" fill="#0e6650" />
              <circle cx="322" cy="110" r="3.5" fill="#dbe2dd" />
              <circle cx="339" cy="110" r="3.5" fill="#dbe2dd" />
              <circle cx="356" cy="110" r="3.5" fill="#f0b64a" />
              <circle cx="322" cy="124" r="3.5" fill="#dbe2dd" />
              <circle cx="339" cy="124" r="3.5" fill="#0e6650" />
              <circle cx="356" cy="124" r="3.5" fill="#dbe2dd" />
            </g>
            <circle cx="364" cy="148" r="22" fill="#ffffff" stroke="#0e6650" stroke-width="3" />
            <path d="M364 137v11l7 5" stroke="#0c2f27" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" />

            <!-- Ordinateur portable avec toge -->
            <rect x="148" y="148" width="124" height="82" rx="12" fill="#134237" stroke="#25a681" stroke-width="2.5" />
            <rect x="158" y="158" width="104" height="62" rx="7" fill="#09241e" />
            <path d="m210 172 22 10-22 10-22-10 22-10Z" fill="#f0b64a" />
            <path d="M197 187v8c0 3 6 6 13 6s13-3 13-6v-8" stroke="#f0b64a" stroke-width="2.5" stroke-linecap="round" />
            <rect x="134" y="232" width="152" height="11" rx="5.5" fill="#071915" stroke="#25a681" stroke-width="1.5" />

            <!-- Graphique barres + flèche -->
            <rect x="304" y="212" width="14" height="30" rx="5" fill="#25a681" fill-opacity="0.4" />
            <rect x="325" y="198" width="14" height="44" rx="5" fill="#25a681" fill-opacity="0.7" />
            <rect x="346" y="180" width="14" height="62" rx="5" fill="#25a681" />
            <path d="M304 190 356 164" stroke="#f0b64a" stroke-width="3.5" stroke-linecap="round" />
            <path d="m346 162 11 1-4 10" stroke="#f0b64a" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </aside>

        <div class="connexion-panneau">
          <section class="connexion">
            <header>
              <img src="favicon.svg" alt="" width="56" height="56" />
              <h1>Suivi des stages</h1>
              <p>Connectez-vous pour ouvrir votre espace.</p>
            </header>

            <form [formGroup]="form" (ngSubmit)="connecter()" novalidate>
              <app-champ pour="email" texte="Email" [controle]="form.controls.email">
                <div class="connexion-champ">
                  <app-icone class="connexion-icone" nom="mail" [taille]="18" />
                  <input
                    id="email"
                    type="email"
                    formControlName="email"
                    autocomplete="username"
                    autocapitalize="none"
                    placeholder="prenom.nom@exemple.tn"
                  />
                </div>
              </app-champ>

              <app-champ
                pour="motDePasse"
                texte="Mot de passe"
                [controle]="form.controls.motDePasse"
              >
                <div class="connexion-champ avec-bascule">
                  <app-icone class="connexion-icone" nom="cadenas" [taille]="18" />
                  <input
                    id="motDePasse"
                    [type]="motDePasseVisible() ? 'text' : 'password'"
                    formControlName="motDePasse"
                    autocomplete="current-password"
                    placeholder="Mot de passe"
                  />
                  <button
                    type="button"
                    class="bascule-passe"
                    (click)="motDePasseVisible.set(!motDePasseVisible())"
                    [attr.aria-label]="
                      motDePasseVisible() ? 'Masquer le mot de passe' : 'Afficher le mot de passe'
                    "
                  >
                    <app-icone [nom]="motDePasseVisible() ? 'oeil-barre' : 'oeil'" [taille]="18" />
                  </button>
                </div>
              </app-champ>

              <button class="bouton principal" [disabled]="actions.occupe()">
                @if (actions.occupe()) {
                  <span class="spinner" aria-hidden="true"></span>
                }
                <span>{{ actions.occupe() ? 'Connexion...' : 'Se connecter' }}</span>
              </button>

              <p class="aide">
                Votre compte est créé par l’administrateur, qui vous remet votre mot de passe.
              </p>
            </form>
          </section>
        </div>
      </div>
    </div>
  `,
})
export class Connexion {
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  protected readonly actions = inject(Actions);
  protected readonly motDePasseVisible = signal(false);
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
