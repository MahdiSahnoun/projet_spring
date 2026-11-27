package Interfaces;
import java.util.*; import spring.jpa.model.EtapeStage;
public interface IEtapeStageService {
    List<EtapeStage> listerEtapesDuStage(Long id); EtapeStage consulterEtape(Long id);
    EtapeStage soumettreEtape(Long id, Long etudiant); EtapeStage validerEtape(Long id, Long enseignant, String commentaire);
    EtapeStage demanderRevision(Long id, Long enseignant, String commentaire);
}
