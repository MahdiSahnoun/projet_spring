import { HttpClient, HttpErrorResponse, HttpInterceptorFn, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Observable, catchError, of, switchMap, tap, throwError } from 'rxjs';
import { Compte, Role } from './modeles';

/** Page d'arrivée de chaque rôle après la connexion. */
export const ESPACES: Record<Role, string> = {
  ADMIN: '/admin',
  ENSEIGNANT: '/encadrant',
  ETUDIANT: '/etudiant',
};

/**
 * Personne connectée. La session vit sur le serveur (cookie inaccessible au
 * JavaScript) : le front n'en garde que le nom et le rôle, pour l'affichage.
 */
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly http = inject(HttpClient);
  readonly compte = signal<Compte | null>(null);
  readonly etudiantId = computed(() => this.idSi('ETUDIANT'));
  readonly enseignantId = computed(() => this.idSi('ENSEIGNANT'));

  /** Au démarrage : reprend la session ouverte et reçoit le jeton CSRF. */
  reprendre(): Observable<Compte | null> {
    return this.http.get<Compte | null>('/api/auth/moi').pipe(
      catchError(() => of(null)),
      tap((compte) => this.compte.set(compte)),
    );
  }

  connecter(email: string, motDePasse: string): Observable<Compte> {
    const corps = new HttpParams({ fromObject: { email, motDePasse } });
    // Une déconnexion efface le jeton CSRF : la lecture préalable en redonne un.
    return this.http.get('/api/auth/moi').pipe(
      switchMap(() => this.http.post<Compte>('/api/auth/connexion', corps)),
      tap((compte) => this.compte.set(compte)),
    );
  }

  deconnecter(): Observable<void> {
    return this.http
      .post<void>('/api/auth/deconnexion', null)
      .pipe(tap(() => this.compte.set(null)));
  }

  private idSi(role: Role): number | null {
    const compte = this.compte();
    return compte?.role === role ? compte.id : null;
  }
}

/** Réserve une route à un rôle ; les autres retournent dans leur espace. */
export const reserveA =
  (role: Role): CanActivateFn =>
  () => {
    const compte = inject(Session).compte();
    return (
      compte?.role === role || inject(Router).createUrlTree([compte ? ESPACES[compte.role] : '/'])
    );
  };

/** Un compte déjà connecté va directement dans son espace. */
export const versSonEspace: CanActivateFn = () => {
  const compte = inject(Session).compte();
  return !compte || inject(Router).createUrlTree([ESPACES[compte.role]]);
};

/** Session expirée ou fermée : retour à la page de connexion. */
export const sessionExpiree: HttpInterceptorFn = (requete, suite) => {
  const session = inject(Session);
  const router = inject(Router);
  return suite(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401 && session.compte()) {
        session.compte.set(null);
        router.navigate(['/']);
      }
      return throwError(() => erreur);
    }),
  );
};
