package spring.jpa.repository;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import spring.jpa.model.*;
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    boolean existsByMatricule(String matricule);
    Page<Etudiant> findByNomLike(String motCle, Pageable pageable);
    @Query("select distinct s.etudiant from Stage s where s.encadrant.id = :idEnseignant and s.statut in :statuts")
    List<Etudiant> findEtudiantsAffectes(@Param("idEnseignant") Long idEnseignant, @Param("statuts") Collection<StatutStage> statuts);
}
