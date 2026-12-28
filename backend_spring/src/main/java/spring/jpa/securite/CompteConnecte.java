package spring.jpa.securite;

import java.util.List;
import java.util.Objects;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import spring.jpa.model.Administrateur;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Personne;

/** Personne connectée, conservée dans la session. L'email sert d'identifiant. */
public class CompteConnecte extends User {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String prenom;
    private final String nomComplet;
    private final Role role;

    public CompteConnecte(Personne personne) {
        super(personne.getEmail(),
                Objects.requireNonNullElse(personne.getMotDePasseHache(), ""),
                List.of(new SimpleGrantedAuthority("ROLE_" + roleDe(personne))));
        this.id = personne.getId();
        this.prenom = personne.getPrenom();
        this.nomComplet = personne.getNomComplet();
        this.role = roleDe(personne);
    }

    private static Role roleDe(Personne personne) {
        if (personne instanceof Administrateur) return Role.ADMIN;
        return personne instanceof Enseignant ? Role.ENSEIGNANT : Role.ETUDIANT;
    }

    public Long getId() {
        return id;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public Role getRole() {
        return role;
    }

    /** L'email peut changer : deux sessions de la même personne se reconnaissent à l'id. */
    @Override
    public boolean equals(Object autre) {
        return autre instanceof CompteConnecte compte && compte.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
