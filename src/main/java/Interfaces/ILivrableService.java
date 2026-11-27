package Interfaces;
import java.util.*; import spring.jpa.model.Livrable;
public interface ILivrableService {
    Livrable deposerLivrable(Long stage, Long etudiant, Long etape, Livrable livrable);
    void supprimerLivrable(Long livrable, Long etudiant); List<Livrable> consulterLivrables(Long stage);
}
