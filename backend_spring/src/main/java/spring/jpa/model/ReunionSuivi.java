package spring.jpa.model;

import java.io.Serializable;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class ReunionSuivi implements Serializable {
    @Id @GeneratedValue private Long id;
    @NotNull @Temporal(TemporalType.TIMESTAMP) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") private Date dateReunion;
    @NotNull @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false) private ModeReunion modeReunion;
    @Size(max = 200) @Column(length = 200) private String lieuOuLien;
    @NotBlank @Size(max = 500) @Column(length = 500, nullable = false) private String ordreDuJour;
    @Size(max = 2000) @Column(length = 2000) private String compteRendu;
    @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false) private StatutReunion statut;
    @ManyToOne(optional = false) private Stage stage;
    public ReunionSuivi() { super(); }
    public ReunionSuivi(Date dateReunion, ModeReunion modeReunion, String lieuOuLien, String ordreDuJour) {
        this.dateReunion = dateReunion; this.modeReunion = modeReunion; this.lieuOuLien = lieuOuLien; this.ordreDuJour = ordreDuJour;
    }
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Date getDateReunion() { return dateReunion; } public void setDateReunion(Date v) { dateReunion = v; }
    public ModeReunion getModeReunion() { return modeReunion; } public void setModeReunion(ModeReunion v) { modeReunion = v; }
    public String getLieuOuLien() { return lieuOuLien; } public void setLieuOuLien(String v) { lieuOuLien = v; }
    public String getOrdreDuJour() { return ordreDuJour; } public void setOrdreDuJour(String v) { ordreDuJour = v; }
    public String getCompteRendu() { return compteRendu; } public void setCompteRendu(String v) { compteRendu = v; }
    public StatutReunion getStatut() { return statut; } public void setStatut(StatutReunion v) { statut = v; }
    public Stage getStage() { return stage; } public void setStage(Stage v) { stage = v; }
    @Override public String toString() { return "ReunionSuivi [id=" + id + ", dateReunion=" + dateReunion + ", modeReunion=" + modeReunion + ", statut=" + statut + "]"; }
}
