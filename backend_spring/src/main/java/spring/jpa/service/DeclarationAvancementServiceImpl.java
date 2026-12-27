package spring.jpa.service;

import static spring.jpa.service.VerificationsMetier.*;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Interfaces.IDeclarationAvancementService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.DeclarationAvancement;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.DeclarationAvancementRepository;

@Service
@Transactional
public class DeclarationAvancementServiceImpl implements IDeclarationAvancementService {

    @Autowired
    private DeclarationAvancementRepository repo;

    @Autowired
    private IStageService stages;

    public DeclarationAvancement declarerAvancement(Long sid, Long eid, DeclarationAvancement d) {
        Stage s = stages.chargerStageDeLEtudiant(sid, eid);
        verifierStatutStage(s, StatutStage.EN_COURS, "déclarer un avancement");
        repo.findFirstByStageIdOrderByDateDeclarationDesc(sid).ifPresent(x -> {
            if (d.getPourcentageAvancement() < x.getPourcentageAvancement()) {
                throw new RegleMetierException("L'avancement ne peut pas diminuer.");
            }
        });
        d.setStage(s);
        d.setDateDeclaration(new Date());
        return repo.save(d);
    }

    public List<DeclarationAvancement> consulterDeclarations(Long id) {
        stages.consulterStage(id);
        return repo.findByStageIdOrderByDateDeclarationDesc(id);
    }
}
