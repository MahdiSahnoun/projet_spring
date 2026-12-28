package Interfaces;
import java.util.*; import org.springframework.data.domain.Page; import spring.jpa.model.*;
public interface IEnseignantService {
    Enseignant ajouterEnseignant(Enseignant e); Enseignant modifierEnseignant(Long id, Enseignant e); void supprimerEnseignant(Long id);
    Enseignant consulterEnseignant(Long id); List<Enseignant> listerEnseignants(); Page<Enseignant> rechercherEnseignantsParNom(String mc, int page, int taille);
    List<Etudiant> consulterEtudiantsAffectes(Long id);
}
