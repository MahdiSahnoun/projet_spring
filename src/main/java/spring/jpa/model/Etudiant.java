package spring.jpa.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Étudiant stagiaire. Il propose lui-même son stage.
 *
 * Relation 1-N avec Stage : un étudiant peut avoir plusieurs stages au fil
 * de son cursus, mais un seul stage actif à la fois (règle vérifiée
 * dans StageServiceImpl).
 */
@Entity
@DiscriminatorValue("etudiant")
public class Etudiant extends Personne {

    @NotBlank
    @Size(max = 20)
    @Column(length = 20, nullable = false, unique = true)
    private String matricule;

    /** Exemple : "3ème année Génie Logiciel". */
    @Size(max = 50)
    @Column(length = 50)
    private String niveau;

    /** Pas de cascade : un stage est créé uniquement par StageService. */
    @OneToMany(mappedBy = "etudiant")
    private Collection<Stage> stages = new ArrayList<Stage>();

    public Etudiant() {
        super();
    }

    public Etudiant(String nom, String prenom, String email,
                    String matricule, String niveau) {

        super(nom, prenom, email);
        this.matricule = matricule;
        this.niveau = niveau;
    }

    @Override
    public String toString() {
        return "Etudiant [id=" + id
                + ", matricule=" + matricule
                + ", nom=" + nom
                + ", prenom=" + prenom
                + ", niveau=" + niveau + "]";
    }

    // Getters et Setters

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    public void setStages(Collection<Stage> stages) {
        this.stages = stages;
    }
}