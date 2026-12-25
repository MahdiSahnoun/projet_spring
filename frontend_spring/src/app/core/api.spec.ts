import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Api } from './api';

describe('Api', () => {
  let api: Api;
  let serveur: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(Api);
    serveur = TestBed.inject(HttpTestingController);
  });
  afterEach(() => serveur.verify());

  it('propose un stage sans envoyer l’identité de l’étudiant', () => {
    const saisie = {
      sujet: 'Suivi',
      description: null,
      dateDebut: '2027-02-01',
      dateFin: '2027-06-01',
    };
    api.proposerStage(2, saisie).subscribe();
    const requete = serveur.expectOne('/api/stages?entrepriseId=2');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body).toEqual(saisie);
    requete.flush({});
  });

  it('recherche par statut ou par sujet, jamais les deux', () => {
    api.rechercherStages('web', 'EN_COURS', 0).subscribe();
    serveur.expectOne('/api/stages/recherche?page=0&taille=10&statut=EN_COURS').flush({});
    api.rechercherStages('web', null, 1).subscribe();
    serveur.expectOne('/api/stages/recherche?page=1&taille=10&sujet=web').flush({});
  });
});
