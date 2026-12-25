package Interfaces;

import spring.jpa.model.Enseignant;
import spring.jpa.model.Etudiant;

/** Comptes de connexion, gérés par l'administrateur. */
public interface ICompteService {

    /** Crée la fiche et son accès ; le mot de passe est obligatoire. */
    Etudiant creerEtudiant(Etudiant etudiant, String motDePasse);

    Enseignant creerEnseignant(Enseignant enseignant, String motDePasse);

    /** Modifie la fiche ; un mot de passe vide conserve l'actuel. */
    Etudiant modifierEtudiant(Long id, Etudiant donnees, String motDePasse);

    Enseignant modifierEnseignant(Long id, Enseignant donnees, String motDePasse);

    void supprimerEtudiant(Long id);

    void supprimerEnseignant(Long id);

    void preparerAdministrateur(String email, String motDePasse);
}
