package spring.jpa.model;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Observation implements Serializable {
    @Id @GeneratedValue private Long id;
    @NotNull @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false) private TypeObservation typeObservation;
    @NotBlank @Size(max = 2000) @Column(length = 2000, nullable = false) private String contenu;
    @Temporal(TemporalType.TIMESTAMP) private Date dateObservation;
    @ManyToOne(optional = false) private Stage stage;
    @ManyToOne private ReunionSuivi reunion;
    @ManyToOne(optional = false) private Enseignant auteur;
    public Observation() { super(); }
    public Observation(TypeObservation typeObservation, String contenu) { this.typeObservation = typeObservation; this.contenu = contenu; }
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public TypeObservation getTypeObservation() { return typeObservation; } public void setTypeObservation(TypeObservation v) { typeObservation = v; }
    public String getContenu() { return contenu; } public void setContenu(String v) { contenu = v; }
    public Date getDateObservation() { return dateObservation; } public void setDateObservation(Date v) { dateObservation = v; }
    public Stage getStage() { return stage; } public void setStage(Stage v) { stage = v; }
    public ReunionSuivi getReunion() { return reunion; } public void setReunion(ReunionSuivi v) { reunion = v; }
    public Enseignant getAuteur() { return auteur; } public void setAuteur(Enseignant v) { auteur = v; }
    @Override public String toString() { return "Observation [id=" + id + ", typeObservation=" + typeObservation + ", dateObservation=" + dateObservation + ", contenu=" + contenu + "]"; }
}
