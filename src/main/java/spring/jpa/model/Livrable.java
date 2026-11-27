package spring.jpa.model;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Livrable implements Serializable {
    @Id @GeneratedValue private Long id;
    @NotBlank @Size(max = 100) @Column(length = 100, nullable = false) private String titre;
    @NotBlank @Size(max = 500) @Pattern(regexp = "^https?://.+", message = "Le lien doit commencer par http:// ou https://")
    @Column(length = 500, nullable = false) private String lien;
    @Size(max = 500) @Column(length = 500) private String description;
    @Temporal(TemporalType.TIMESTAMP) private Date dateDepot;
    @ManyToOne(optional = false) private Stage stage;
    @ManyToOne private EtapeStage etape;
    public Livrable() { super(); }
    public Livrable(String titre, String lien, String description) { this.titre = titre; this.lien = lien; this.description = description; }
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public String getTitre() { return titre; } public void setTitre(String v) { titre = v; }
    public String getLien() { return lien; } public void setLien(String v) { lien = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public Date getDateDepot() { return dateDepot; } public void setDateDepot(Date v) { dateDepot = v; }
    public Stage getStage() { return stage; } public void setStage(Stage v) { stage = v; }
    public EtapeStage getEtape() { return etape; } public void setEtape(EtapeStage v) { etape = v; }
    @Override public String toString() { return "Livrable [id=" + id + ", titre=" + titre + ", lien=" + lien + ", dateDepot=" + dateDepot + "]"; }
}
