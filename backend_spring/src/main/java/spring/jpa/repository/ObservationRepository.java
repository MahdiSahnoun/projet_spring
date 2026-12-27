package spring.jpa.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Observation;
public interface ObservationRepository extends JpaRepository<Observation, Long> {
    List<Observation> findByStageIdOrderByDateObservationDesc(Long id);
    void deleteByAuteurId(Long auteurId);
}
