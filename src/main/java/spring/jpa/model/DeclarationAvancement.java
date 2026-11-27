package spring.jpa.model;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class DeclarationAvancement implements Serializable {
    @Id @GeneratedValue private Long id;
    @Temporal(TemporalType.TIMESTAMP) private Date dateDeclaration;
    @NotBlank @Size(max = 1000) @Column(length = 1000, nullable = false) private String description;
    @Min(0) @Max(100) private int pourcentageAvancement;
    @ManyToOne(optional = false) private Stage stage;
    public DeclarationAvancement() { super(); }
    public DeclarationAvancement(String description, int pourcentageAvancement) { this.description = description; this.pourcentageAvancement = pourcentageAvancement; }
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Date getDateDeclaration() { return dateDeclaration; } public void setDateDeclaration(Date v) { dateDeclaration = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public int getPourcentageAvancement() { return pourcentageAvancement; } public void setPourcentageAvancement(int v) { pourcentageAvancement = v; }
    public Stage getStage() { return stage; } public void setStage(Stage v) { stage = v; }
    @Override public String toString() { return "DeclarationAvancement [id=" + id + ", dateDeclaration=" + dateDeclaration + ", pourcentageAvancement=" + pourcentageAvancement + "]"; }
}
