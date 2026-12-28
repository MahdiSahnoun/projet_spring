package spring.jpa.service;

import static spring.jpa.service.VerificationsMetier.*;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Interfaces.IEnseignantService;
import Interfaces.IReunionSuiviService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.StatutReunion;
import spring.jpa.model.StatutStage;
import spring.jpa.model.Stage;
import spring.jpa.repository.ReunionSuiviRepository;

@Service
@Transactional
public class ReunionSuiviServiceImpl implements IReunionSuiviService {

    @Autowired
    private ReunionSuiviRepository repo;

    @Autowired
    private IStageService stages;

    @Autowired
    private IEnseignantService enseignants;

    public ReunionSuivi planifierReunion(Long sid, Long eid, ReunionSuivi r) {
        Stage s = stages.chargerStageDeLEncadrant(sid, eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "planifier une réunion");
        verifierDateFuture(r.getDateReunion(), "date de la réunion");
        r.setStage(s);
        r.setStatut(StatutReunion.PLANIFIEE);
        r.setCompteRendu(null);
        return repo.save(r);
    }

    private ReunionSuivi planifiee(Long id, Long eid) {
        ReunionSuivi r = repo.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion", id));
        stages.chargerStageDeLEncadrant(r.getStage().getId(), eid);
        if (r.getStatut() != StatutReunion.PLANIFIEE) {
            throw new RegleMetierException(
                    "Seule une réunion planifiée peut être modifiée, tenue ou annulée.");
        }
        return r;
    }

    public ReunionSuivi modifierReunion(Long id, Long eid, ReunionSuivi d) {
        ReunionSuivi r = planifiee(id, eid);
        verifierDateFuture(d.getDateReunion(), "date de la réunion");
        r.setDateReunion(d.getDateReunion());
        r.setModeReunion(d.getModeReunion());
        r.setLieuOuLien(d.getLieuOuLien());
        r.setOrdreDuJour(d.getOrdreDuJour());
        return repo.save(r);
    }

    public ReunionSuivi enregistrerCompteRendu(Long id, Long eid, String c) {
        verifierTexteRenseigne(c, "compte rendu");
        ReunionSuivi r = planifiee(id, eid);
        if (r.getDateReunion().after(new Date())) {
            throw new RegleMetierException("La réunion n'a pas encore eu lieu.");
        }
        r.setCompteRendu(c);
        r.setStatut(StatutReunion.TENUE);
        return repo.save(r);
    }

    public ReunionSuivi annulerReunion(Long id, Long eid) {
        ReunionSuivi r = planifiee(id, eid);
        r.setStatut(StatutReunion.ANNULEE);
        return repo.save(r);
    }

    public List<ReunionSuivi> consulterReunionsDuStage(Long id) {
        stages.consulterStage(id);
        return repo.findByStageIdOrderByDateReunionDesc(id);
    }

    public List<ReunionSuivi> consulterReunionsAVenir(Long id) {
        enseignants.consulterEnseignant(id);
        return repo.findByStageEncadrantIdAndStatutAndDateReunionAfterOrderByDateReunionAsc(
                id, StatutReunion.PLANIFIEE, new Date());
    }
}
