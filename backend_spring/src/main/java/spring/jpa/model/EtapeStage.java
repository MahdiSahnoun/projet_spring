package spring.jpa.model;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;

@Entity
public class EtapeStage implements Serializable {
    @Id @GeneratedValue private Long id;
    @Enumerated(EnumType.STRING) @Column(length = 30, nullable = false) private TypeEtape typeEtape;
    @Column(nullable = false) private int ordre;
    @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false) private StatutEtape statut;
    @Temporal(TemporalType.TIMESTAMP) private Date dateSoumission;
    @Temporal(TemporalType.TIMESTAMP) private Date dateValidation;
    @Column(length = 500) private String commentaireEncadrant;
    @ManyToOne(optional = false) private Stage stage;
    public EtapeStage() { super(); }
    public EtapeStage(TypeEtape typeEtape) {
        this.typeEtape = typeEtape; this.ordre = typeEtape.getOrdre(); this.statut = StatutEtape.A_FAIRE;
    }
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public TypeEtape getTypeEtape() { return typeEtape; } public void setTypeEtape(TypeEtape v) { typeEtape = v; }
    public int getOrdre() { return ordre; } public void setOrdre(int v) { ordre = v; }
    public StatutEtape getStatut() { return statut; } public void setStatut(StatutEtape v) { statut = v; }
    public Date getDateSoumission() { return dateSoumission; } public void setDateSoumission(Date v) { dateSoumission = v; }
    public Date getDateValidation() { return dateValidation; } public void setDateValidation(Date v) { dateValidation = v; }
    public String getCommentaireEncadrant() { return commentaireEncadrant; } public void setCommentaireEncadrant(String v) { commentaireEncadrant = v; }
    public Stage getStage() { return stage; } public void setStage(Stage v) { stage = v; }
    @Override public String toString() { return "EtapeStage [id=" + id + ", typeEtape=" + typeEtape + ", ordre=" + ordre + ", statut=" + statut + "]"; }
}
