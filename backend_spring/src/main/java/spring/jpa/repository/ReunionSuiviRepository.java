package spring.jpa.repository;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.transaction.Transactional;
import spring.jpa.model.*;
public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {
    List<ReunionSuivi> findByStageIdOrderByDateReunionDesc(Long id);
    List<ReunionSuivi> findByStageEncadrantIdAndStatutAndDateReunionAfterOrderByDateReunionAsc(Long id, StatutReunion statut, Date date);
    @Modifying @Transactional
    @Query("update ReunionSuivi r set r.statut = spring.jpa.model.StatutReunion.ANNULEE where r.stage.id = :idStage and r.statut = spring.jpa.model.StatutReunion.PLANIFIEE")
    int annulerReunionsPlanifiees(@Param("idStage") Long idStage);
}
