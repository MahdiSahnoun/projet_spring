package spring.jpa.model;
/**
* Étapes de progression d'un stage, dans l'ordre où elles doivent être validées.
* Les 5 étapes sont créées automatiquement lors de la proposition du stage.
*/

public enum TypeEtape {
	CAHIER_DES_CHARGES(1, "Cahier des charges"),
	CONCEPTION(2, "Conception"),
	REALISATION(3, "Réalisation"),
	TESTS_ET_RECETTE(4, "Tests et recette"),
	RAPPORT_FINAL(5, "Rapport final");
	private final int ordre;
	private final String libelle;
	TypeEtape(int ordre, String libelle) {
	this.ordre = ordre;
	this.libelle = libelle;
	}
	public int getOrdre() {
	return ordre;
	}
	public String getLibelle() {
	return libelle;
	}


}
