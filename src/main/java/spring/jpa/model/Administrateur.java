package spring.jpa.model;


import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * Administrateur pédagogique : gère les référentiels (étudiants, enseignants,
 * entreprises), affecte les encadrants et consulte les statistiques.
 */
@Entity
@DiscriminatorValue("administrateur")
public class Administrateur extends Personne {

    /** Exemple : "Responsable des stages". */
    @Size(max = 50)
    @Column(length = 50)
    private String fonction;

    public Administrateur() {
        super();
    }

    public Administrateur(String nom, String prenom, String email, String fonction) {
        super(nom, prenom, email);
        this.fonction = fonction;
    }

    @Override
    public String toString() {
        return "Administrateur [id=" + id
                + ", nom=" + nom
                + ", prenom=" + prenom
                + ", fonction=" + fonction + "]";
    }

    // Getters et Setters

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }
}