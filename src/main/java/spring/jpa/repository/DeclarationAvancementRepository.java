package spring.jpa.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.DeclarationAvancement;
public interface DeclarationAvancementRepository extends JpaRepository<DeclarationAvancement, Long> {
    List<DeclarationAvancement> findByStageIdOrderByDateDeclarationDesc(Long id);
    Optional<DeclarationAvancement> findFirstByStageIdOrderByDateDeclarationDesc(Long id);
}
