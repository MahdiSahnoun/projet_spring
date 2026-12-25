/** Types échangés avec l'API REST (voir ApiDtos.java). */

export type StatutStage = 'PROPOSE' | 'EN_COURS' | 'TERMINE' | 'VALIDE' | 'ANNULE';
export type StatutEtape = 'A_FAIRE' | 'SOUMISE' | 'VALIDEE' | 'A_REVOIR';
export type StatutReunion = 'PLANIFIEE' | 'TENUE' | 'ANNULEE';
export type ModeReunion = 'PRESENTIEL' | 'DISTANCIEL';
export type TypeObservation = 'OBSERVATION' | 'RECOMMANDATION';

export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

export interface Compte {
  id: number;
  prenom: string;
  nomComplet: string;
  email: string;
  role: Role;
}

export interface Etudiant {
  id: number;
  nom: string;
  prenom: string;
  nomComplet: string;
  email: string;
  matricule: string;
  niveau: string | null;
  accesActif: boolean;
}

export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  nomComplet: string;
  email: string;
  grade: string | null;
  departement: string | null;
  accesActif: boolean;
}

export interface Entreprise {
  id: number;
  raisonSociale: string;
  secteurActivite: string | null;
  adresse: string | null;
  telephone: string | null;
  emailContact: string | null;
}

export interface Stage {
  id: number;
  sujet: string;
  description: string | null;
  dateDebut: string;
  dateFin: string;
  dateCreation: string;
  statut: StatutStage;
  etudiantId: number;
  etudiantNom: string;
  entrepriseId: number;
  entrepriseNom: string;
  encadrantId: number | null;
  encadrantNom: string | null;
}

export interface StageSaisie {
  sujet: string;
  description: string | null;
  dateDebut: string;
  dateFin: string;
}

export interface Etape {
  id: number;
  typeEtape: string;
  ordre: number;
  statut: StatutEtape;
  dateSoumission: string | null;
  dateValidation: string | null;
  commentaireEncadrant: string | null;
}

export interface Declaration {
  id: number;
  dateDeclaration: string;
  description: string;
  pourcentageAvancement: number;
}

export interface Livrable {
  id: number;
  titre: string;
  lien: string;
  description: string | null;
  dateDepot: string;
  etapeId: number | null;
  etapeType: string | null;
}

export interface LivrableSaisie {
  titre: string;
  lien: string;
  description: string | null;
  etapeId: number | null;
}

export interface Reunion {
  id: number;
  dateReunion: string;
  modeReunion: ModeReunion;
  lieuOuLien: string | null;
  ordreDuJour: string;
  compteRendu: string | null;
  statut: StatutReunion;
  stageId: number;
}

export interface ReunionSaisie {
  dateReunion: string;
  modeReunion: ModeReunion;
  lieuOuLien: string | null;
  ordreDuJour: string;
}

export interface Observation {
  id: number;
  typeObservation: TypeObservation;
  contenu: string;
  dateObservation: string;
  reunionId: number | null;
  auteurNom: string;
}

export interface Statistiques {
  nombreTotalStages: number;
  nombrePropositionsSansEncadrant: number;
  nombreStagesEnRetard: number;
  tauxEtapesValidees: number;
  nombreStagesParStatut: Partial<Record<StatutStage, number>>;
  nombreStagesParEntreprise: Record<string, number>;
  nombreStagesParEncadrant: Record<string, number>;
}

export interface PageResultat<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ErreurApi {
  status: number;
  message: string;
  fieldErrors?: Record<string, string>;
}

/** Libellés français des énumérations du serveur. */
export const LIBELLES: Record<string, string> = {
  PROPOSE: 'Proposé',
  EN_COURS: 'En cours',
  TERMINE: 'Terminé',
  VALIDE: 'Validé',
  ANNULE: 'Annulé',
  A_FAIRE: 'À faire',
  SOUMISE: 'Soumise',
  VALIDEE: 'Validée',
  A_REVOIR: 'À revoir',
  PLANIFIEE: 'Planifiée',
  TENUE: 'Tenue',
  ANNULEE: 'Annulée',
  PRESENTIEL: 'Présentiel',
  DISTANCIEL: 'Distanciel',
  OBSERVATION: 'Observation',
  RECOMMANDATION: 'Recommandation',
  CAHIER_DES_CHARGES: 'Cahier des charges',
  CONCEPTION: 'Conception',
  REALISATION: 'Réalisation',
  TESTS_ET_RECETTE: 'Tests et recette',
  RAPPORT_FINAL: 'Rapport final',
};

export const libelle = (code: string | null | undefined): string =>
  code ? (LIBELLES[code] ?? code) : '';
