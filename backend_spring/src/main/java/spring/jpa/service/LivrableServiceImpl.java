package spring.jpa.service;

import static spring.jpa.service.VerificationsMetier.*;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Interfaces.IEtapeStageService;
import Interfaces.ILivrableService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Livrable;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutEtape;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.LivrableRepository;

@Service
@Transactional
public class LivrableServiceImpl implements ILivrableService {

    @Autowired
    private LivrableRepository repo;

    @Autowired
    private IStageService stages;

    @Autowired
    private IEtapeStageService etapes;

    public Livrable deposerLivrable(Long sid, Long eid, Long etid, Livrable l) {
        Stage s = stages.chargerStageDeLEtudiant(sid, eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "déposer un livrable");
        if (etid != null) {
            EtapeStage e = etapes.consulterEtape(etid);
            if (!e.getStage().getId().equals(sid)) {
                throw new RegleMetierException("Cette étape n'appartient pas au stage indiqué.");
            }
            if (e.getStatut() == StatutEtape.VALIDEE) {
                throw new RegleMetierException(
                        "Impossible de déposer un livrable sur une étape déjà validée.");
            }
            l.setEtape(e);
        }
        l.setStage(s);
        l.setDateDepot(new Date());
        return repo.save(l);
    }

    public void supprimerLivrable(Long id, Long eid) {
        Livrable l = repo.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livrable", id));
        Stage s = stages.chargerStageDeLEtudiant(l.getStage().getId(), eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "supprimer un livrable");
        if (l.getEtape() != null && l.getEtape().getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException(
                    "Impossible de supprimer un livrable d'une étape déjà validée.");
        }
        s.getLivrables().remove(l);
    }

    public List<Livrable> consulterLivrables(Long id) {
        stages.consulterStage(id);
        return repo.findByStageIdOrderByDateDepotDesc(id);
    }
}
