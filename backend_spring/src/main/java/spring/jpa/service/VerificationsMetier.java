package spring.jpa.service;

import java.util.Date;

import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;

public final class VerificationsMetier {
    private VerificationsMetier() {
    }

    public static void verifierStatutStage(Stage s, StatutStage attendu, String action) {
        if (s.getStatut() != attendu) {
            throw new RegleMetierException("Impossible de " + action + " : le stage doit être « "
                    + attendu.getLibelle() + " » (statut actuel : « " + s.getStatut().getLibelle() + " »).");
        }
    }

    public static void verifierPeriode(Date debut, Date fin) {
        if (debut == null || fin == null) {
            throw new RegleMetierException("Les dates de début et de fin sont obligatoires.");
        }
        if (!fin.after(debut)) {
            throw new RegleMetierException("La date de fin doit être postérieure à la date de début.");
        }
    }

    public static void verifierDateFuture(Date date, String champ) {
        if (date == null || !date.after(new Date())) {
            throw new RegleMetierException("La " + champ + " doit être dans le futur.");
        }
    }

    public static void verifierTexteRenseigne(String texte, String champ) {
        if (texte == null || texte.isBlank()) {
            throw new RegleMetierException("Le champ « " + champ + " » est obligatoire.");
        }
    }
}
