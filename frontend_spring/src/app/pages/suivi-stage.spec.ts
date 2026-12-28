import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { SuiviStage } from './suivi-stage';

const etape = (ordre: number, statut: string) => ({
  id: ordre,
  ordre,
  statut,
  typeEtape: 'CONCEPTION',
  dateSoumission: null,
  dateValidation: null,
  commentaireEncadrant: null,
});

async function afficher(mode: string, statutEtape: string): Promise<string> {
  TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
  const fixture = TestBed.createComponent(SuiviStage);
  fixture.componentRef.setInput('id', 5);
  fixture.componentRef.setInput('mode', mode);
  await fixture.whenStable();
  const serveur = TestBed.inject(HttpTestingController);
  serveur.expectOne('/api/stages/5').flush({
    id: 5,
    sujet: 'Sujet test',
    statut: 'EN_COURS',
    dateDebut: '2027-02-01',
    dateFin: '2027-06-01',
    dateCreation: '2027-01-01T10:00:00',
    etudiantNom: 'A',
    entrepriseNom: 'B',
  });
  serveur.expectOne('/api/stages/5/etapes').flush([etape(1, 'VALIDEE'), etape(2, statutEtape)]);
  for (const x of ['declarations', 'livrables', 'reunions', 'observations']) {
    serveur.expectOne(`/api/stages/5/${x}`).flush([]);
  }
  await fixture.whenStable();
  return (fixture.nativeElement as HTMLElement).textContent!;
}

describe('SuiviStage', () => {
  it('laisse l’étudiant soumettre l’étape courante', async () => {
    const texte = await afficher('etudiant', 'A_FAIRE');
    expect(texte).toContain('Soumettre cette étape');
    expect(texte).not.toContain('Valider l’étape');
  });

  it('laisse l’encadrant décider d’une étape soumise', async () => {
    const texte = await afficher('encadrant', 'SOUMISE');
    expect(texte).toContain('Valider l’étape');
    expect(texte).toContain('Demander une révision');
  });

  it('ne propose aucune décision à l’administrateur', async () => {
    const texte = await afficher('admin', 'SOUMISE');
    expect(texte).not.toContain('Valider l’étape');
    expect(texte).not.toContain('Soumettre cette étape');
  });

  it('affiche un état de chargement puis un bouton Réessayer en cas d’erreur', async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(SuiviStage);
    fixture.componentRef.setInput('id', 5);
    fixture.componentRef.setInput('mode', 'admin');
    await fixture.whenStable();

    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('[aria-busy="true"]')).not.toBeNull();

    const serveur = TestBed.inject(HttpTestingController);
    serveur.expectOne('/api/stages/5').flush({ message: 'Indisponible' }, { status: 500, statusText: 'Erreur' });
    for (const x of ['etapes', 'declarations', 'livrables', 'reunions', 'observations']) {
      serveur.match(`/api/stages/5/${x}`);
    }
    await fixture.whenStable();

    expect(el.textContent).toContain('Chargement impossible');
    expect(el.textContent).toContain('Réessayer');
  });
});
