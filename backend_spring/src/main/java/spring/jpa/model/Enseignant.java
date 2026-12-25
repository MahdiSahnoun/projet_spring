package spring.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("enseignant")
public class Enseignant extends Personne {
    @Size(max = 50) @Column(length = 50) private String grade;
    @Size(max = 50) @Column(length = 50) private String departement;
    @OneToMany(mappedBy = "encadrant") private Collection<Stage> stagesEncadres = new ArrayList<>();
    public Enseignant() { super(); }
    public Enseignant(String nom, String prenom, String email, String grade, String departement) {
        super(nom, prenom, email); this.grade = grade; this.departement = departement;
    }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }
    public Collection<Stage> getStagesEncadres() { return stagesEncadres; }
    public void setStagesEncadres(Collection<Stage> stagesEncadres) { this.stagesEncadres = stagesEncadres; }
    @Override public String toString() { return "Enseignant [id=" + id + ", nom=" + nom + ", prenom=" + prenom
            + ", grade=" + grade + ", departement=" + departement + "]"; }
}
