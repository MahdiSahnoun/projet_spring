package Interfaces;
import java.util.*; import org.springframework.data.domain.Page; import spring.jpa.model.Entreprise;
public interface IEntrepriseService {
    Entreprise ajouterEntreprise(Entreprise e); Entreprise modifierEntreprise(Long id, Entreprise e); void supprimerEntreprise(Long id);
    Entreprise consulterEntreprise(Long id); List<Entreprise> listerEntreprises(); Page<Entreprise> rechercherEntreprisesParRaisonSociale(String mc, int page, int taille);
}
