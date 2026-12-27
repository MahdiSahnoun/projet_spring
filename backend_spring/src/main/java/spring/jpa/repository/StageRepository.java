package spring.jpa.repository;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import spring.jpa.model.*;
public interface StageRepository extends JpaRepository<Stage, Long> {
    boolean existsByEtudiantIdAndStatutIn(Long id, Collection<StatutStage> statuts);
    boolean existsByEtudiantId(Long id); boolean existsByEntrepriseId(Long id); boolean existsByEncadrantId(Long id);
    List<Stage> findByEtudiantIdOrderByDateCreationDesc(Long id);
    Optional<Stage> findFirstByEtudiantIdAndStatutIn(Long id, Collection<StatutStage> statuts);
    List<Stage> findByEncadrantIdOrderByDateDebutAsc(Long id);
    List<Stage> findByEncadrantIsNullAndStatut(StatutStage statut);
    Page<Stage> findBySujetLike(String motCle, Pageable pageable); Page<Stage> findByStatut(StatutStage statut, Pageable pageable);
    long countByStatut(StatutStage statut); long countByEncadrantIsNullAndStatut(StatutStage statut);
    long countByStatutAndDateFinBefore(StatutStage statut, Date date);
    @Query("select s.entreprise.raisonSociale, count(s) from Stage s group by s.entreprise.raisonSociale order by count(s) desc")
    List<Object[]> compterStagesParEntreprise();
    @Query("select s.encadrant.nom, s.encadrant.prenom, count(s) from Stage s where s.encadrant is not null group by s.encadrant.id, s.encadrant.nom, s.encadrant.prenom order by count(s) desc")
    List<Object[]> compterStagesParEncadrant();
}
