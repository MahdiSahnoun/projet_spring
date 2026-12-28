package spring.jpa.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Livrable;
public interface LivrableRepository extends JpaRepository<Livrable, Long> {
    List<Livrable> findByStageIdOrderByDateDepotDesc(Long id);
}
