package spring.jpa.service;

import java.nio.charset.StandardCharsets;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import Interfaces.ICompteService;
import Interfaces.IEnseignantService;
import Interfaces.IEtudiantService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Administrateur;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Personne;
import spring.jpa.repository.AdministrateurRepository;
import spring.jpa.repository.PersonneRepository;
import spring.jpa.securite.CompteConnecte;

@Service
@Transactional
public class CompteServiceImpl implements ICompteService {

    private static final int LONGUEUR_MIN = 8;
    /** Limite de l'algorithme BCrypt, en octets. */
    private static final int OCTETS_MAX = 72;

    private final IEtudiantService etudiants;
    private final IEnseignantService enseignants;
    private final PersonneRepository personnes;
    private final AdministrateurRepository administrateurs;
    private final PasswordEncoder encodeur;
    private final SessionRegistry sessions;

    public CompteServiceImpl(
            IEtudiantService etudiants,
            IEnseignantService enseignants,
            PersonneRepository personnes,
            AdministrateurRepository administrateurs,
            PasswordEncoder encodeur,
            SessionRegistry sessions) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.personnes = personnes;
        this.administrateurs = administrateurs;
        this.encodeur = encodeur;
        this.sessions = sessions;
    }

    @Override
    public Etudiant creerEtudiant(Etudiant etudiant, String motDePasse) {
        etudiant.setMotDePasseHache(hacher(motDePasse));
        return etudiants.ajouterEtudiant(etudiant);
    }

    @Override
    public Enseignant creerEnseignant(Enseignant enseignant, String motDePasse) {
        enseignant.setMotDePasseHache(hacher(motDePasse));
        return enseignants.ajouterEnseignant(enseignant);
    }

    @Override
    public Etudiant modifierEtudiant(Long id, Etudiant donnees, String motDePasse) {
        String email = etudiants.consulterEtudiant(id).getEmail();
        Etudiant modifie = etudiants.modifierEtudiant(id, donnees);
        mettreAJourAcces(modifie, email, motDePasse);
        return modifie;
    }

    @Override
    public Enseignant modifierEnseignant(Long id, Enseignant donnees, String motDePasse) {
        String email = enseignants.consulterEnseignant(id).getEmail();
        Enseignant modifie = enseignants.modifierEnseignant(id, donnees);
        mettreAJourAcces(modifie, email, motDePasse);
        return modifie;
    }

    @Override
    public void supprimerEtudiant(Long id) {
        etudiants.supprimerEtudiant(id);
        fermerSessions(id);
    }

    @Override
    public void supprimerEnseignant(Long id) {
        enseignants.supprimerEnseignant(id);
        fermerSessions(id);
    }

    @Override
    public void preparerAdministrateur(String email, String motDePasse) {
        Administrateur admin = administrateurs.findAll().stream().findFirst()
                .orElseGet(() -> new Administrateur("Pédagogique", "Administrateur", email,
                        "Responsable des stages"));
        if (admin.getId() == null || !admin.getEmail().equals(email)) {
            if (personnes.existsByEmail(email)) {
                throw new RegleMetierException("ADMIN_EMAIL est déjà l'email d'un étudiant ou d'un enseignant.");
            }
            admin.setEmail(email);
        }
        if (admin.getMotDePasseHache() == null || !encodeur.matches(motDePasse, admin.getMotDePasseHache())) {
            admin.setMotDePasseHache(hacher(motDePasse));
        }
        administrateurs.save(admin);
    }

    private void mettreAJourAcces(Personne personne, String ancienEmail, String motDePasse) {
        boolean nouveau = motDePasse != null && !motDePasse.isBlank();
        if (nouveau) {
            personne.setMotDePasseHache(hacher(motDePasse));
        }
        if (nouveau || !ancienEmail.equals(personne.getEmail())) {
            fermerSessions(personne.getId());
        }
    }

    private String hacher(String motDePasse) {
        VerificationsMetier.verifierTexteRenseigne(motDePasse, "mot de passe");
        if (motDePasse.length() < LONGUEUR_MIN
                || motDePasse.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAX) {
            throw new RegleMetierException(
                    "Le mot de passe doit contenir entre " + LONGUEUR_MIN
                            + " et " + OCTETS_MAX + " caractères.");
        }
        return encodeur.encode(motDePasse);
    }

    /** Oblige la personne à se reconnecter après un changement de ses accès. */
    private void fermerSessions(Long id) {
        sessions.getAllPrincipals().stream()
                .filter(p -> p instanceof CompteConnecte compte && compte.getId().equals(id))
                .flatMap(p -> sessions.getAllSessions(p, false).stream())
                .forEach(SessionInformation::expireNow);
    }
}
