package spring.jpa.model;

import java.util.List;
/**
* Cycle de vie d'un stage.
*
* PROPOSE --(admin affecte un encadrant)--> EN_COURS
* EN_COURS --(dernière étape validée, automatique)--> TERMINE
* TERMINE --(validation finale par l'encadrant)--> VALIDE
* PROPOSE / EN_COURS / TERMINE --(annulation)--> ANNULE
*/
public enum StatutStage {
	PROPOSE("Proposé"),
	EN_COURS("En cours"),
	TERMINE("Terminé"),
	VALIDE("Validé"),
	ANNULE("Annulé");
	private final String libelle;
	StatutStage(String libelle) {
	this.libelle = libelle;
	}
	public String getLibelle() {
		return libelle;
		}
		/** Statuts d'un stage "non clôturé" : un étudiant ne peut en avoir qu'un seul. */
		public static List<StatutStage> statutsActifs() {
			return List.of(PROPOSE, EN_COURS, TERMINE);
		}
}

