package Interfaces;
import java.util.*; import org.springframework.data.domain.Page; import spring.jpa.model.*;
public interface IStageService {
    Stage proposerStage(Long idEtudiant, Long idEntreprise, Stage stage);
    Stage modifierStagePropose(Long idStage, Long idEtudiant, Long idEntreprise, Stage stage);
    Stage retirerProposition(Long idStage, Long idEtudiant); Stage affecterEncadrant(Long idStage, Long idEnseignant);
    Stage annulerStage(Long idStage); Stage validerStage(Long idStage, Long idEnseignant); Stage consulterStage(Long id);
    Optional<Stage> consulterStageActifDeLEtudiant(Long id); List<Stage> consulterHistoriqueStagesDeLEtudiant(Long id);
    List<Stage> consulterStagesEncadres(Long id); List<Stage> listerPropositionsSansEncadrant();
    Page<Stage> rechercherStagesParSujet(String mc, int page, int taille); Page<Stage> listerStagesParStatut(StatutStage statut, int page, int taille);
    Stage chargerStageDeLEtudiant(Long idStage, Long idEtudiant); Stage chargerStageDeLEncadrant(Long idStage, Long idEnseignant);
}
