package Interfaces;
import java.util.*; import org.springframework.data.domain.Page; import spring.jpa.model.Etudiant;
public interface IEtudiantService {
    Etudiant ajouterEtudiant(Etudiant e); Etudiant modifierEtudiant(Long id, Etudiant e); void supprimerEtudiant(Long id);
    Etudiant consulterEtudiant(Long id); List<Etudiant> listerEtudiants(); Page<Etudiant> rechercherEtudiantsParNom(String mc, int page, int taille);
}
