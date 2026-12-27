package Interfaces;
import java.util.*; import spring.jpa.model.DeclarationAvancement;
public interface IDeclarationAvancementService {
    DeclarationAvancement declarerAvancement(Long stage, Long etudiant, DeclarationAvancement declaration);
    List<DeclarationAvancement> consulterDeclarations(Long stage);
}
