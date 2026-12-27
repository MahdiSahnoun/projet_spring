package spring.jpa.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import spring.jpa.model.ModeReunion;
import spring.jpa.model.StatutStage;
import spring.jpa.model.TypeObservation;
import spring.jpa.securite.CompteConnecte;
import spring.jpa.securite.Role;

public final class ApiDtos {
    private ApiDtos() {
    }

    /** Personne connectée, telle que le front la reçoit. */
    public record CompteDto(Long id, String prenom, String nomComplet, String email, Role role) {
        public static CompteDto de(CompteConnecte compte) {
            return new CompteDto(compte.getId(), compte.getPrenom(), compte.getNomComplet(),
                    compte.getUsername(), compte.getRole());
        }
    }

    public record EtudiantWrite(
            @NotBlank @Size(max = 50) String nom,
            @NotBlank @Size(max = 50) String prenom,
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(max = 20) String matricule,
            @Size(max = 50) String niveau,
            @Size(max = 72) String motDePasse) {
    }

    public record EtudiantDto(Long id, String nom, String prenom, String nomComplet,
                              String email, String matricule, String niveau,
                              boolean accesActif) {
    }

    public record EnseignantWrite(
            @NotBlank @Size(max = 50) String nom,
            @NotBlank @Size(max = 50) String prenom,
            @NotBlank @Email @Size(max = 100) String email,
            @Size(max = 50) String grade,
            @Size(max = 50) String departement,
            @Size(max = 72) String motDePasse) {
    }

    public record EnseignantDto(Long id, String nom, String prenom, String nomComplet,
                                String email, String grade, String departement,
                                boolean accesActif) {
    }

    public record EntrepriseWrite(
            @NotBlank @Size(max = 100) String raisonSociale,
            @Size(max = 50) String secteurActivite,
            @Size(max = 150) String adresse,
            @Size(max = 20) String telephone,
            @Email @Size(max = 100) String emailContact) {
    }

    public record EntrepriseDto(Long id, String raisonSociale, String secteurActivite,
                                String adresse, String telephone, String emailContact) {
    }

    public record StageWrite(
            @NotBlank @Size(min = 5, max = 150) String sujet,
            @Size(max = 1000) String description,
            @NotNull LocalDate dateDebut,
            @NotNull LocalDate dateFin) {
    }

    public record StageDto(Long id, String sujet, String description,
                           LocalDate dateDebut, LocalDate dateFin, LocalDateTime dateCreation,
                           StatutStage statut, Long etudiantId, String etudiantNom,
                           Long entrepriseId, String entrepriseNom,
                           Long encadrantId, String encadrantNom) {
    }

    public record EtapeDto(Long id, String typeEtape, int ordre, String statut,
                           LocalDateTime dateSoumission, LocalDateTime dateValidation,
                           String commentaireEncadrant) {
    }

    public record DeclarationWrite(
            @NotBlank @Size(max = 1000) String description,
            @Min(0) @Max(100) int pourcentageAvancement) {
    }

    public record DeclarationDto(Long id, LocalDateTime dateDeclaration, String description,
                                 int pourcentageAvancement) {
    }

    public record LivrableWrite(
            @NotBlank @Size(max = 100) String titre,
            @NotBlank @Size(max = 500) @Pattern(regexp = "^https?://.+",
                    message = "Le lien doit commencer par http:// ou https://") String lien,
            @Size(max = 500) String description,
            Long etapeId) {
    }

    public record LivrableDto(Long id, String titre, String lien, String description,
                              LocalDateTime dateDepot, Long etapeId, String etapeType) {
    }

    public record ReunionWrite(
            @NotNull LocalDateTime dateReunion,
            @NotNull ModeReunion modeReunion,
            @Size(max = 200) String lieuOuLien,
            @NotBlank @Size(max = 500) String ordreDuJour) {
    }

    public record ReunionDto(Long id, LocalDateTime dateReunion, ModeReunion modeReunion,
                             String lieuOuLien, String ordreDuJour, String compteRendu,
                             String statut, Long stageId) {
    }

    public record CompteRenduWrite(@NotBlank @Size(max = 2000) String compteRendu) {
    }

    public record ObservationWrite(
            @NotNull TypeObservation typeObservation,
            @NotBlank @Size(max = 2000) String contenu,
            Long reunionId) {
    }

    public record ObservationDto(Long id, TypeObservation typeObservation, String contenu,
                                 LocalDateTime dateObservation, Long reunionId, String auteurNom) {
    }

    public record EtapeDecisionWrite(@Size(max = 500) String commentaire) {
    }

    public record AffectationWrite(@NotNull Long enseignantId) {
    }

    public record PageDto<T>(List<T> content, int number, int size, long totalElements,
                             int totalPages, boolean first, boolean last) {
        public static <S, T> PageDto<T> from(Page<S> page,
                                             java.util.function.Function<S, T> mapper) {
            return new PageDto<>(page.getContent().stream().map(mapper).toList(),
                    page.getNumber(), page.getSize(), page.getTotalElements(),
                    page.getTotalPages(), page.isFirst(), page.isLast());
        }
    }

    public record ErrorDto(LocalDateTime timestamp, int status, String error,
                           String message, String path, Map<String, String> fieldErrors) {
    }
}
