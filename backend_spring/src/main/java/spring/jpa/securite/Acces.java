package spring.jpa.securite;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import spring.jpa.repository.StageRepository;

/** Règles de lecture utilisées par @PreAuthorize et par les gabarits Thymeleaf. */
@Component("acces")
@Transactional
public class Acces {

    private final StageRepository stages;

    public Acces(StageRepository stages) {
        this.stages = stages;
    }

    /** Compte connecté, ou null pour un visiteur. */
    public CompteConnecte compte() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        return authentification != null
                && authentification.getPrincipal() instanceof CompteConnecte compte ? compte : null;
    }

    /** L'administrateur, ou l'étudiant / l'enseignant dont c'est le dossier. */
    public boolean personne(Role role, Long id) {
        CompteConnecte compte = compte();
        return compte != null && (compte.getRole() == Role.ADMIN
                || compte.getRole() == role && compte.getId().equals(id));
    }

    public boolean etudiant(Long id) {
        return personne(Role.ETUDIANT, id);
    }

    public boolean enseignant(Long id) {
        return personne(Role.ENSEIGNANT, id);
    }

    /** L'administrateur, l'étudiant du stage ou son encadrant. */
    public boolean stage(Long id) {
        CompteConnecte compte = compte();
        if (compte == null) return false;
        return switch (compte.getRole()) {
            case ADMIN -> true;
            case ETUDIANT -> stages.findById(id).filter(s -> s.appartientA(compte.getId())).isPresent();
            case ENSEIGNANT -> stages.findById(id).filter(s -> s.estEncadrePar(compte.getId())).isPresent();
        };
    }
}
