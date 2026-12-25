package spring.jpa.securite;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import Interfaces.ICompteService;

/**
 * Prépare le compte administrateur au démarrage, d'après ADMIN_EMAIL et
 * ADMIN_MOT_DE_PASSE (fichier .env). Changer ces valeurs puis redémarrer
 * suffit à changer les accès de l'administrateur.
 */
@Component
public class InitialisationAdministrateur implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(InitialisationAdministrateur.class);

    private final ICompteService comptes;
    private final String email;
    private final String motDePasse;

    public InitialisationAdministrateur(ICompteService comptes,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.mot-de-passe:}") String motDePasse) {
        this.comptes = comptes;
        this.email = email.trim();
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isEmpty() || motDePasse.isEmpty()) {
            LOG.warn("ADMIN_EMAIL ou ADMIN_MOT_DE_PASSE absent : le compte administrateur n'est pas préparé.");
            return;
        }
        comptes.preparerAdministrateur(email, motDePasse);
        LOG.info("Compte administrateur prêt.");
    }
}
