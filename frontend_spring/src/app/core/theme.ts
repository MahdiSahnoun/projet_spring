import { DOCUMENT } from '@angular/common';
import { Injectable, computed, inject, signal } from '@angular/core';

export type ModeTheme = 'clair' | 'sombre';

const CLE_STOCKAGE = 'suivi-stages-theme';

/** Gère le thème clair / sombre avec détection système et persistance locale. */
@Injectable({ providedIn: 'root' })
export class Theme {
  private readonly doc = inject(DOCUMENT);
  readonly mode = signal<ModeTheme>(this.lireInitial());
  readonly estSombre = computed(() => this.mode() === 'sombre');

  constructor() {
    this.appliquer(this.mode());
  }

  basculer(): void {
    this.definir(this.estSombre() ? 'clair' : 'sombre');
  }

  definir(mode: ModeTheme): void {
    this.mode.set(mode);
    try {
      this.doc.defaultView?.localStorage.setItem(CLE_STOCKAGE, mode);
    } catch {
      // Stockage indisponible (navigation privée stricte).
    }
    this.appliquer(mode);
  }

  private lireInitial(): ModeTheme {
    try {
      const enregistre = this.doc.defaultView?.localStorage.getItem(CLE_STOCKAGE);
      if (enregistre === 'clair' || enregistre === 'sombre') return enregistre;
    } catch {
      // Ignore si localStorage est bloqué.
    }
    const media = this.doc.defaultView?.matchMedia?.('(prefers-color-scheme: dark)');
    return media?.matches ? 'sombre' : 'clair';
  }

  private appliquer(mode: ModeTheme): void {
    const racine = this.doc.documentElement;
    if (mode === 'sombre') {
      racine.dataset['theme'] = 'sombre';
    } else {
      delete racine.dataset['theme'];
    }
    const meta = this.doc.querySelector('meta[name="theme-color"]');
    meta?.setAttribute('content', mode === 'sombre' ? '#081411' : '#0c2f27');
  }
}
