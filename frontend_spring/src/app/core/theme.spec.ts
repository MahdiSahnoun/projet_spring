import { TestBed } from '@angular/core/testing';
import { Theme } from './theme';

describe('Theme', () => {
  beforeEach(() => {
    localStorage.clear();
    delete document.documentElement.dataset['theme'];
    TestBed.resetTestingModule();
  });

  it('démarre en mode clair par défaut et bascule vers le mode sombre', () => {
    const theme = TestBed.inject(Theme);
    expect(theme.mode()).toBe('clair');
    expect(theme.estSombre()).toBe(false);
    expect(document.documentElement.dataset['theme']).toBeUndefined();

    theme.basculer();
    expect(theme.mode()).toBe('sombre');
    expect(theme.estSombre()).toBe(true);
    expect(document.documentElement.dataset['theme']).toBe('sombre');
    expect(localStorage.getItem('suivi-stages-theme')).toBe('sombre');

    theme.basculer();
    expect(theme.mode()).toBe('clair');
    expect(document.documentElement.dataset['theme']).toBeUndefined();
    expect(localStorage.getItem('suivi-stages-theme')).toBe('clair');
  });

  it('restaure la préférence sombre depuis localStorage', () => {
    localStorage.setItem('suivi-stages-theme', 'sombre');
    const theme = TestBed.inject(Theme);
    expect(theme.mode()).toBe('sombre');
    expect(document.documentElement.dataset['theme']).toBe('sombre');
  });
});
