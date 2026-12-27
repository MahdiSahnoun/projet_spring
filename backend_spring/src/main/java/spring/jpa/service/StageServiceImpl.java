package spring.jpa.service;

import static spring.jpa.service.VerificationsMetier.*;

import java.util.*;

import Interfaces.IEnseignantService;
import Interfaces.IEntrepriseService;
import Interfaces.IEtudiantService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import spring.jpa.exception.*;
import spring.jpa.model.*;
import spring.jpa.repository.*;

@Service
@Transactional
public class StageServiceImpl implements IStageService {

    @Autowired
    private StageRepository stages;

    @Autowired
    private ReunionSuiviRepository reunions;

    @Autowired
    private IEtudiantService etudiants;

    @Autowired
    private IEntrepriseService entreprises;

    @Autowired
    private IEnseignantService enseignants;

    public Stage proposerStage(Long eid, Long entrId, Stage s) {
        Etudiant e = etudiants.consulterEtudiant(eid);
        Entreprise en = entreprises.consulterEntreprise(entrId);
        verifierPeriode(s.getDateDebut(), s.getDateFin());

        if (stages.existsByEtudiantIdAndStatutIn(eid, StatutStage.statutsActifs())) {
            throw new RegleMetierException(
                    "Vous avez déjà un stage proposé ou en cours : un seul stage actif est autorisé.");
        }

        s.setEtudiant(e);
        s.setEntreprise(en);
        s.setEncadrant(null);
        s.setStatut(StatutStage.PROPOSE);
        s.setDateCreation(new Date());
        for (TypeEtape t : TypeEtape.values()) {
            s.ajouterEtape(new EtapeStage(t));
        }
        return stages.save(s);
    }

    public Stage modifierStagePropose(Long id, Long eid, Long enid, Stage d) {
        Stage s = chargerStageDeLEtudiant(id, eid);
        verifierStatutStage(s, StatutStage.PROPOSE, "modifier le stage");
        verifierPeriode(d.getDateDebut(), d.getDateFin());
        s.setSujet(d.getSujet());
        s.setDescription(d.getDescription());
        s.setDateDebut(d.getDateDebut());
        s.setDateFin(d.getDateFin());
        s.setEntreprise(entreprises.consulterEntreprise(enid));
        return stages.save(s);
    }

    public Stage retirerProposition(Long id, Long eid) {
        Stage s = chargerStageDeLEtudiant(id, eid);
        verifierStatutStage(s, StatutStage.PROPOSE, "retirer la proposition");
        s.setStatut(StatutStage.ANNULE);
        return stages.save(s);
    }

    public Stage affecterEncadrant(Long id, Long eid) {
        Stage s = consulterStage(id);
        if (s.getStatut() != StatutStage.PROPOSE && s.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException(
                    "Un encadrant ne peut être affecté qu'à un stage proposé ou en cours.");
        }
        s.setEncadrant(enseignants.consulterEnseignant(eid));
        if (s.getStatut() == StatutStage.PROPOSE) {
            s.setStatut(StatutStage.EN_COURS);
        }
        return stages.save(s);
    }

    public Stage annulerStage(Long id) {
        Stage s = consulterStage(id);
        if (!StatutStage.statutsActifs().contains(s.getStatut())) {
            throw new RegleMetierException("Seul un stage non clôturé peut être annulé.");
        }
        reunions.annulerReunionsPlanifiees(id);
        s.setStatut(StatutStage.ANNULE);
        return stages.save(s);
    }

    public Stage validerStage(Long id, Long eid) {
        Stage s = chargerStageDeLEncadrant(id, eid);
        verifierStatutStage(s, StatutStage.TERMINE, "valider le stage");
        s.setStatut(StatutStage.VALIDE);
        return stages.save(s);
    }

    public Stage consulterStage(Long id) {
        return stages.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Stage", id));
    }

    public Optional<Stage> consulterStageActifDeLEtudiant(Long id) {
        return stages.findFirstByEtudiantIdAndStatutIn(id, StatutStage.statutsActifs());
    }

    public List<Stage> consulterHistoriqueStagesDeLEtudiant(Long id) {
        return stages.findByEtudiantIdOrderByDateCreationDesc(id);
    }

    public List<Stage> consulterStagesEncadres(Long id) {
        return stages.findByEncadrantIdOrderByDateDebutAsc(id);
    }

    public List<Stage> listerPropositionsSansEncadrant() {
        return stages.findByEncadrantIsNullAndStatut(StatutStage.PROPOSE);
    }

    public Page<Stage> rechercherStagesParSujet(String mc, int p, int t) {
        return stages.findBySujetLike("%" + mc + "%", PageRequest.of(p, t));
    }

    public Page<Stage> listerStagesParStatut(StatutStage s, int p, int t) {
        return stages.findByStatut(s, PageRequest.of(p, t));
    }

    public Stage chargerStageDeLEtudiant(Long id, Long eid) {
        Stage s = consulterStage(id);
        if (!s.appartientA(eid)) {
            throw new AccesRefuseException("Ce stage n'appartient pas à l'étudiant connecté.");
        }
        return s;
    }

    public Stage chargerStageDeLEncadrant(Long id, Long eid) {
        Stage s = consulterStage(id);
        if (!s.estEncadrePar(eid)) {
            throw new AccesRefuseException("Vous n'êtes pas l'encadrant de ce stage.");
        }
        return s;
    }
}
