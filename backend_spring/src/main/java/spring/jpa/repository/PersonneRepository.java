package spring.jpa.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Personne;
public interface PersonneRepository extends JpaRepository<Personne, Long> {
    Optional<Personne> findByEmail(String email);
    boolean existsByEmail(String email);
}
