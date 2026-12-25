import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Declaration,
  Enseignant,
  Entreprise,
  Etape,
  Etudiant,
  Livrable,
  LivrableSaisie,
  Observation,
  PageResultat,
  Reunion,
  ReunionSaisie,
  Stage,
  StageSaisie,
  Statistiques,
  StatutStage,
  TypeObservation,
} from './modeles';

/** Opérations communes aux étudiants, enseignants et entreprises. */
export class Ressource<T> {
  constructor(
    private readonly http: HttpClient,
    private readonly url: string,
  ) {}

  lister(): Observable<T[]> {
    return this.http.get<T[]>(this.url);
  }
  consulter(id: number): Observable<T> {
    return this.http.get<T>(`${this.url}/${id}`);
  }
  ajouter(saisie: object): Observable<T> {
    return this.http.post<T>(this.url, saisie);
  }
  modifier(id: number, saisie: object): Observable<T> {
    return this.http.put<T>(`${this.url}/${id}`, saisie);
  }
  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

/** Point d'accès unique à l'API REST de Spring Boot. */
@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  readonly etudiants = new Ressource<Etudiant>(this.http, '/api/etudiants');
  readonly enseignants = new Ressource<Enseignant>(this.http, '/api/enseignants');
  readonly entreprises = new Ressource<Entreprise>(this.http, '/api/entreprises');

  statistiques() {
    return this.http.get<Statistiques>('/api/statistiques');
  }

  // --- Stages ---
  stage(id: number) {
    return this.http.get<Stage>(`/api/stages/${id}`);
  }
  propositions() {
    return this.http.get<Stage[]>('/api/stages/propositions');
  }
  /** Le serveur filtre par statut ou par sujet, jamais les deux à la fois. */
  rechercherStages(sujet: string, statut: StatutStage | null, page: number, taille = 10) {
    let params = new HttpParams().set('page', page).set('taille', taille);
    params = statut ? params.set('statut', statut) : params.set('sujet', sujet);
    return this.http.get<PageResultat<Stage>>('/api/stages/recherche', { params });
  }
  historique(etudiantId: number) {
    return this.http.get<Stage[]>(`/api/stages/etudiant/${etudiantId}/historique`);
  }
  stagesEncadres(enseignantId: number) {
    return this.http.get<Stage[]>(`/api/stages/enseignant/${enseignantId}`);
  }
  proposerStage(entrepriseId: number, saisie: StageSaisie) {
    return this.http.post<Stage>('/api/stages', saisie, { params: { entrepriseId } });
  }
  modifierProposition(id: number, entrepriseId: number, saisie: StageSaisie) {
    return this.http.put<Stage>(`/api/stages/${id}`, saisie, {
      params: { entrepriseId },
    });
  }
  retirerProposition(id: number) {
    return this.http.delete<Stage>(`/api/stages/${id}/proposition`);
  }
  affecterEncadrant(id: number, enseignantId: number) {
    return this.http.put<Stage>(`/api/stages/${id}/encadrant`, { enseignantId });
  }
  annulerStage(id: number) {
    return this.http.put<Stage>(`/api/stages/${id}/annulation`, null);
  }
  validerStage(id: number) {
    return this.http.put<Stage>(`/api/stages/${id}/validation`, null);
  }

  // --- Étapes ---
  etapes(stageId: number) {
    return this.http.get<Etape[]>(`/api/stages/${stageId}/etapes`);
  }
  soumettreEtape(id: number) {
    return this.http.put<Etape>(`/api/etapes/${id}/soumission`, null);
  }
  deciderEtape(id: number, decision: 'validation' | 'revision', commentaire: string | null) {
    return this.http.put<Etape>(`/api/etapes/${id}/${decision}`, { commentaire });
  }

  // --- Avancement et livrables ---
  declarations(stageId: number) {
    return this.http.get<Declaration[]>(`/api/stages/${stageId}/declarations`);
  }
  declarer(stageId: number, saisie: { description: string; pourcentageAvancement: number }) {
    return this.http.post<Declaration>(`/api/stages/${stageId}/declarations`, saisie);
  }
  livrables(stageId: number) {
    return this.http.get<Livrable[]>(`/api/stages/${stageId}/livrables`);
  }
  deposerLivrable(stageId: number, saisie: LivrableSaisie) {
    return this.http.post<Livrable>(`/api/stages/${stageId}/livrables`, saisie);
  }
  supprimerLivrable(id: number) {
    return this.http.delete<void>(`/api/livrables/${id}`);
  }

  // --- Réunions ---
  reunions(stageId: number) {
    return this.http.get<Reunion[]>(`/api/stages/${stageId}/reunions`);
  }
  reunionsAVenir(enseignantId: number) {
    return this.http.get<Reunion[]>(`/api/enseignants/${enseignantId}/reunions-a-venir`);
  }
  planifierReunion(stageId: number, saisie: ReunionSaisie) {
    return this.http.post<Reunion>(`/api/stages/${stageId}/reunions`, saisie);
  }
  modifierReunion(id: number, saisie: ReunionSaisie) {
    return this.http.put<Reunion>(`/api/reunions/${id}`, saisie);
  }
  enregistrerCompteRendu(id: number, compteRendu: string) {
    return this.http.put<Reunion>(`/api/reunions/${id}/compte-rendu`, { compteRendu });
  }
  annulerReunion(id: number) {
    return this.http.put<Reunion>(`/api/reunions/${id}/annulation`, null);
  }

  // --- Observations ---
  observations(stageId: number) {
    return this.http.get<Observation[]>(`/api/stages/${stageId}/observations`);
  }
  ajouterObservation(
    stageId: number,
    saisie: { typeObservation: TypeObservation; contenu: string; reunionId: number | null },
  ) {
    return this.http.post<Observation>(`/api/stages/${stageId}/observations`, saisie);
  }
}
