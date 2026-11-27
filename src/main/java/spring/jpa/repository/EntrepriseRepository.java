package spring.jpa.repository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Entreprise;
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
    boolean existsByRaisonSociale(String raisonSociale);
    Page<Entreprise> findByRaisonSocialeLike(String motCle, Pageable pageable);
}
