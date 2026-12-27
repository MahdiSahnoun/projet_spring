package spring.jpa.repository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Enseignant;
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    Page<Enseignant> findByNomLike(String motCle, Pageable pageable);
}
