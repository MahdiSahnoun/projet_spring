package spring.jpa.service;
import java.util.*;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.stereotype.Service;

import Interfaces.IObservationService;
import Interfaces.IStageService;
import jakarta.transaction.Transactional;import spring.jpa.exception.*;import spring.jpa.model.*;import spring.jpa.repository.*;
@Service @Transactional public class ObservationServiceImpl implements IObservationService {
 @Autowired private ObservationRepository repo;@Autowired private ReunionSuiviRepository reunions;@Autowired private IStageService stages;
 public Observation ajouterObservation(Long sid,Long eid,Long rid,Observation o){Stage s=stages.chargerStageDeLEncadrant(sid,eid);if(s.getStatut()!=StatutStage.EN_COURS&&s.getStatut()!=StatutStage.TERMINE)throw new RegleMetierException("Les observations sont possibles uniquement sur un stage en cours ou terminé.");if(rid!=null){ReunionSuivi r=reunions.findById(rid).orElseThrow(()->new RessourceIntrouvableException("Réunion",rid));if(!r.getStage().getId().equals(sid))throw new RegleMetierException("Cette réunion n'appartient pas au stage indiqué.");o.setReunion(r);}o.setStage(s);o.setAuteur(s.getEncadrant());o.setDateObservation(new Date());return repo.save(o);}
 public List<Observation> consulterObservationsDuStage(Long id){stages.consulterStage(id);return repo.findByStageIdOrderByDateObservationDesc(id);}
}
