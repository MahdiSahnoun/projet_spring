package spring.jpa.service;

import static spring.jpa.service.VerificationsMetier.*;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Interfaces.IEtapeStageService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutEtape;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EtapeStageRepository;
import spring.jpa.repository.StageRepository;

@Service
@Transactional
public class EtapeStageServiceImpl implements IEtapeStageService {

    @Autowired
    private EtapeStageRepository repo;

    @Autowired
    private StageRepository stages;

    @Autowired
    private IStageService stageService;

    public List<EtapeStage> listerEtapesDuStage(Long id) {
        stageService.consulterStage(id);
        return repo.findByStageIdOrderByOrdreAsc(id);
    }

    public EtapeStage consulterEtape(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Étape", id));
    }

    public EtapeStage soumettreEtape(Long id, Long eid) {
        EtapeStage e = consulterEtape(id);
        Stage s = stageService.chargerStageDeLEtudiant(e.getStage().getId(), eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "soumettre une étape");
        if (e.getStatut() != StatutEtape.A_FAIRE && e.getStatut() != StatutEtape.A_REVOIR) {
            throw new RegleMetierException(
                    "Seule une étape « à faire » ou « à revoir » peut être soumise.");
        }
        if (e.getOrdre() > 1
                && repo.findByStageIdAndOrdre(s.getId(), e.getOrdre() - 1)
                        .orElseThrow()
                        .getStatut() != StatutEtape.VALIDEE) {
            throw new RegleMetierException(
                    "L'étape précédente doit être validée avant la soumission.");
        }
        e.setStatut(StatutEtape.SOUMISE);
        e.setDateSoumission(new Date());
        return repo.save(e);
    }

    private EtapeStage soumise(Long id, Long eid) {
        EtapeStage e = consulterEtape(id);
        Stage s = stageService.chargerStageDeLEncadrant(e.getStage().getId(), eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "traiter une étape");
        if (e.getStatut() != StatutEtape.SOUMISE) {
            throw new RegleMetierException(
                    "Seule une étape soumise peut être validée ou renvoyée en révision.");
        }
        return e;
    }

    public EtapeStage validerEtape(Long id, Long eid, String c) {
        EtapeStage e = soumise(id, eid);
        e.setStatut(StatutEtape.VALIDEE);
        e.setDateValidation(new Date());
        e.setCommentaireEncadrant(c);
        repo.save(e);
        if (repo.countByStageIdAndStatutNot(e.getStage().getId(), StatutEtape.VALIDEE) == 0) {
            e.getStage().setStatut(StatutStage.TERMINE);
            stages.save(e.getStage());
        }
        return e;
    }

    public EtapeStage demanderRevision(Long id, Long eid, String c) {
        verifierTexteRenseigne(c, "commentaire de révision");
        EtapeStage e = soumise(id, eid);
        e.setStatut(StatutEtape.A_REVOIR);
        e.setCommentaireEncadrant(c);
        return repo.save(e);
    }
}
