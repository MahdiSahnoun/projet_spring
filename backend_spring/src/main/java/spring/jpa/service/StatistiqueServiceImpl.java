package spring.jpa.service;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Interfaces.IStatistiqueService;
import jakarta.transaction.Transactional;
import spring.jpa.model.StatutEtape;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EtapeStageRepository;
import spring.jpa.repository.StageRepository;

@Service
@Transactional
public class StatistiqueServiceImpl implements IStatistiqueService {

    @Autowired
    private StageRepository stages;

    @Autowired
    private EtapeStageRepository etapes;

    public StatistiquesStages calculerStatistiques() {
        StatistiquesStages s = new StatistiquesStages();
        s.setNombreTotalStages(stages.count());

        Map<StatutStage, Long> ps = new LinkedHashMap<>();
        for (StatutStage x : StatutStage.values()) {
            ps.put(x, stages.countByStatut(x));
        }
        s.setNombreStagesParStatut(ps);

        Map<String, Long> pe = new LinkedHashMap<>();
        for (Object[] x : stages.compterStagesParEntreprise()) {
            pe.put((String) x[0], (Long) x[1]);
        }
        s.setNombreStagesParEntreprise(pe);

        Map<String, Long> pi = new LinkedHashMap<>();
        for (Object[] x : stages.compterStagesParEncadrant()) {
            pi.put(x[1] + " " + x[0], (Long) x[2]);
        }
        s.setNombreStagesParEncadrant(pi);

        s.setNombrePropositionsSansEncadrant(
                stages.countByEncadrantIsNullAndStatut(StatutStage.PROPOSE));
        s.setNombreStagesEnRetard(
                stages.countByStatutAndDateFinBefore(StatutStage.EN_COURS, new Date()));

        long total = etapes.countByStageStatutNot(StatutStage.ANNULE);
        s.setTauxEtapesValidees(
                total == 0
                        ? 0
                        : Math.round(
                                        etapes.countByStatutAndStageStatutNot(
                                                        StatutEtape.VALIDEE, StatutStage.ANNULE)
                                                * 1000.0
                                                / total)
                                / 10.0);
        return s;
    }
}
