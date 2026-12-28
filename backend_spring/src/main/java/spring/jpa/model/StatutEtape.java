package spring.jpa.model;

/**
* Cycle de vie d'une étape de stage.
*
* A_FAIRE --(l'étudiant soumet)--> SOUMISE
* SOUMISE --(l'encadrant valide)--> VALIDEE
* SOUMISE --(l'encadrant demande révision)--> A_REVOIR
* A_REVOIR --(l'étudiant soumet à nouveau)--> SOUMISE
*/
public enum StatutEtape {
	A_FAIRE,
	SOUMISE,
	VALIDEE,
	A_REVOIR,
}