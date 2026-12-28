import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { routes } from '../app.routes';
import { Role } from './modeles';
import { Session, sessionExpiree } from './session';

const compte = (role: Role) => ({ id: 4, prenom: 'A', nomComplet: 'A B', email: 'a@t.tn', role });

describe('Session', () => {
  let session: Session;
  let serveur: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([sessionExpiree])),
        provideHttpClientTesting(),
        provideRouter(routes),
      ],
    });
    session = TestBed.inject(Session);
    serveur = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  it('envoie les identifiants dans le corps, pas dans l’adresse', () => {
    session.connecter('a@t.tn', 'secret+1').subscribe();
    serveur.expectOne('/api/auth/moi').flush(null);
    const requete = serveur.expectOne('/api/auth/connexion').request;
    expect(requete.body.toString()).toBe('email=a@t.tn&motDePasse=secret%2B1');
  });

  it('garde chaque rôle dans son espace', async () => {
    await router.navigateByUrl('/admin');
    expect(router.url).toBe('/');
    session.compte.set(compte('ETUDIANT'));
    await router.navigateByUrl('/admin/etudiants');
    expect(router.url).toBe('/etudiant');
    await router.navigateByUrl('/encadrant');
    expect(router.url).toBe('/etudiant');
    session.compte.set(compte('ADMIN'));
    await router.navigateByUrl('/encadrant');
    expect(router.url).toBe('/admin');
  });

  it('oublie le compte quand le serveur ferme la session', () => {
    session.compte.set(compte('ENSEIGNANT'));
    TestBed.inject(HttpClient)
      .get('/api/stages/1')
      .subscribe({ error: () => {} });
    serveur.expectOne('/api/stages/1').flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(session.compte()).toBeNull();
  });
});
