package spring.jpa.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "TYPE_PERSONNE")
/**
* Classe mère de tous les acteurs de l'application .
*
* Stratégie JOINED : une table "personne" pour les attributs communs,
* plus une table par sous-classe (etudiant, enseignant, administrateur)
* dont la clé primaire est aussi une clé étrangère vers "personne".
*
* La classe est abstraite : on ne crée jamais une "Personne" seule.
*/
public abstract class Personne implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    protected Long id;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50, nullable = false)
    protected String nom;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50, nullable = false)
    protected String prenom;

    @NotBlank
    @Email
    @Column(length = 100, nullable = false, unique = true)
    protected String email;

    /** Empreinte BCrypt ; vide tant que l'administrateur n'a pas donné d'accès. */
    @Column(name = "mot_de_passe", length = 100)
    protected String motDePasseHache;

    public Personne() {
        super();
    }

    public Personne(String nom, String prenom, String email) {
        super();
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    /** Nom affiché dans les vues : Prénom Nom. */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    // Getters et setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasseHache() {
        return motDePasseHache;
    }

    public void setMotDePasseHache(String motDePasseHache) {
        this.motDePasseHache = motDePasseHache;
    }
}