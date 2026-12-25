package spring.jpa.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entité centrale du domaine : relie un étudiant, une entreprise
 * et (après affectation par l'admin) un enseignant encadrant.
 *
 * Le stage est l'agrégat qui "possède" son suivi : étapes, déclarations
 * d'avancement, livrables, réunions et observations. Ces éléments n'ont pas
 * de sens sans le stage : d'où CascadeType.ALL + orphanRemoval.
 *
 * Les relations vers Etudiant / Entreprise / Enseignant ne portent pas
 * d'annotation de validation : elles sont renseignées par StageService,
 * pas par le formulaire.
 */
@Entity
public class Stage implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	private Long id;

	@NotBlank
	@Size(min = 5, max = 150)
	@Column(length = 150, nullable = false)
	private String sujet;

	@Size(max = 1000)
	@Column(length = 1000)
	private String description;

	@NotNull
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date dateDebut;

	@NotNull
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date dateFin;

	/** Renseignée automatiquement par le service. */
	@Temporal(TemporalType.TIMESTAMP)
	private Date dateCreation;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private StatutStage statut;

	@ManyToOne(optional = false)
	private Etudiant etudiant;

	@ManyToOne(optional = false)
	private Entreprise entreprise;

	/** Null tant que l'administrateur n'a pas affecté d'encadrant. */
	@ManyToOne
	private Enseignant encadrant;

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("ordre ASC")
	private List<EtapeStage> etapes = new ArrayList<EtapeStage>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	private Collection<DeclarationAvancement> declarations = new ArrayList<DeclarationAvancement>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	private Collection<Livrable> livrables = new ArrayList<Livrable>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	private Collection<ReunionSuivi> reunions = new ArrayList<ReunionSuivi>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	private Collection<Observation> observations = new ArrayList<Observation>();

	public Stage() {
		super();
	}

	public Stage(String sujet, String description, Date dateDebut, Date dateFin) {
		super();
		this.sujet = sujet;
		this.description = description;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
	}

	/** Maintient les deux côtés de la relation bidirectionnelle Stage <-> EtapeStage. */
	public void ajouterEtape(EtapeStage etape) {
		etape.setStage(this);
		this.etapes.add(etape);
	}

	public boolean estEncadrePar(Long idEnseignant) {
		return encadrant != null && encadrant.getId().equals(idEnseignant);
	}

	public boolean appartientA(Long idEtudiant) {
		return etudiant != null && etudiant.getId().equals(idEtudiant);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Date getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(Date dateDebut) {
		this.dateDebut = dateDebut;
	}

	public Date getDateFin() {
		return dateFin;
	}

	public void setDateFin(Date dateFin) {
		this.dateFin = dateFin;
	}

	public Date getDateCreation() {
		return dateCreation;
	}

	public void setDateCreation(Date dateCreation) {
		this.dateCreation = dateCreation;
	}

	public StatutStage getStatut() {
		return statut;
	}

	public void setStatut(StatutStage statut) {
		this.statut = statut;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(Etudiant etudiant) {
		this.etudiant = etudiant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}

	public Enseignant getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(Enseignant encadrant) {
		this.encadrant = encadrant;
	}

	public List<EtapeStage> getEtapes() {
		return etapes;
	}

	public void setEtapes(List<EtapeStage> etapes) {
		this.etapes = etapes;
	}

	public Collection<DeclarationAvancement> getDeclarations() {
		return declarations;
	}

	public void setDeclarations(Collection<DeclarationAvancement> declarations) {
		this.declarations = declarations;
	}

	public Collection<Livrable> getLivrables() {
		return livrables;
	}

	public void setLivrables(Collection<Livrable> livrables) {
		this.livrables = livrables;
	}

	public Collection<ReunionSuivi> getReunions() {
		return reunions;
	}

	public void setReunions(Collection<ReunionSuivi> reunions) {
		this.reunions = reunions;
	}

	public Collection<Observation> getObservations() {
		return observations;
	}

	public void setObservations(Collection<Observation> observations) {
		this.observations = observations;
	}

	@Override
	public String toString() {
		return "Stage [id=" + id + ", sujet=" + sujet + ", statut=" + statut
				+ ", dateDebut=" + dateDebut + ", dateFin=" + dateFin + "]";
	}
}