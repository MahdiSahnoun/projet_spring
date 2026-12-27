package spring.jpa.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.*;
public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {
    List<EtapeStage> findByStageIdOrderByOrdreAsc(Long id);
    Optional<EtapeStage> findByStageIdAndOrdre(Long id, int ordre);
    long countByStageIdAndStatutNot(Long id, StatutEtape statut);
    long countByStageStatutNot(StatutStage statut);
    long countByStatutAndStageStatutNot(StatutEtape statut, StatutStage stageStatut);
}
