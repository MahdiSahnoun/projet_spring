package spring.jpa.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entreprise d'accueil, gérée par l'administrateur.
 * L'étudiant choisit une entreprise existante lorsqu'il propose son stage.
 */
@Entity
public class Entreprise implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	private Long id;

	@NotBlank
	@Size(max = 100)
	@Column(length = 100, nullable = false, unique = true)
	private String raisonSociale;

	@Size(max = 50)
	@Column(length = 50)
	private String secteurActivite;

	@Size(max = 150)
	@Column(length = 150)
	private String adresse;

	@Size(max = 20)
	@Column(length = 20)
	private String telephone;

	@Email
	@Size(max = 100)
	@Column(length = 100)
	private String emailContact;

	/**
	 * Pas de CascadeType.REMOVE : supprimer une entreprise ne doit jamais
	 * effacer l'historique des stages (suppression refusée par le service).
	 */
	@OneToMany(mappedBy = "entreprise")
	private Collection<Stage> stages = new ArrayList<Stage>();

	public Entreprise() {
		super();
	}

	public Entreprise(String raisonSociale, String secteurActivite, String adresse,
			String telephone, String emailContact) {
		super();
		this.raisonSociale = raisonSociale;
		this.secteurActivite = secteurActivite;
		this.adresse = adresse;
		this.telephone = telephone;
		this.emailContact = emailContact;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRaisonSociale() {
		return raisonSociale;
	}

	public void setRaisonSociale(String raisonSociale) {
		this.raisonSociale = raisonSociale;
	}

	public String getSecteurActivite() {
		return secteurActivite;
	}

	public void setSecteurActivite(String secteurActivite) {
		this.secteurActivite = secteurActivite;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public String getEmailContact() {
		return emailContact;
	}

	public void setEmailContact(String emailContact) {
		this.emailContact = emailContact;
	}

	public Collection<Stage> getStages() {
		return stages;
	}

	public void setStages(Collection<Stage> stages) {
		this.stages = stages;
	}

	@Override
	public String toString() {
		return "Entreprise [id=" + id + ", raisonSociale=" + raisonSociale
				+ ", secteurActivite=" + secteurActivite + ", adresse=" + adresse + "]";
	}
}