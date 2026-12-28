package Interfaces;
import java.util.*; import spring.jpa.model.ReunionSuivi;
public interface IReunionSuiviService {
    ReunionSuivi planifierReunion(Long stage, Long enseignant, ReunionSuivi reunion);
    ReunionSuivi modifierReunion(Long reunion, Long enseignant, ReunionSuivi donnees);
    ReunionSuivi enregistrerCompteRendu(Long reunion, Long enseignant, String compteRendu);
    ReunionSuivi annulerReunion(Long reunion, Long enseignant);
    List<ReunionSuivi> consulterReunionsDuStage(Long stage); List<ReunionSuivi> consulterReunionsAVenir(Long enseignant);
}
