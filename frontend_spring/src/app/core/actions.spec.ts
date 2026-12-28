import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { Actions } from './actions';

describe('Actions', () => {
  it('annonce le succès puis exécute la suite', () => {
    const actions = TestBed.inject(Actions);
    let recu = 0;
    actions.executer(of(7), 'Enregistré.', (r) => (recu = r));
    expect(recu).toBe(7);
    expect(actions.message()).toEqual({ texte: 'Enregistré.', erreur: false });
    expect(actions.occupe()).toBe(false);
  });

  it('place les erreurs du serveur dans les champs du formulaire', () => {
    const actions = TestBed.inject(Actions);
    const form = new FormGroup({ email: new FormControl('x') });
    const erreur = new HttpErrorResponse({
      status: 400,
      error: { message: 'Champs invalides.', fieldErrors: { email: 'Adresse incorrecte' } },
    });
    actions.executer(
      throwError(() => erreur),
      '',
      () => {},
      form,
    );
    expect(form.controls.email.errors).toEqual({ serveur: 'Adresse incorrecte' });
    expect(actions.message()).toEqual({ texte: 'Champs invalides.', erreur: true });
  });
});
