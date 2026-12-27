package spring.jpa.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import spring.jpa.model.DeclarationAvancement;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Stage;

import static spring.jpa.api.dto.ApiDtos.*;

public final class ApiMapper {
    private static final ZoneId ZONE = ZoneId.systemDefault();

    private ApiMapper() {
    }

    public static EtudiantDto toDto(Etudiant entity) {
        return new EtudiantDto(entity.getId(), entity.getNom(), entity.getPrenom(),
                entity.getNomComplet(), entity.getEmail(), entity.getMatricule(), entity.getNiveau(),
                entity.getMotDePasseHache() != null);
    }

    public static Etudiant toEntity(EtudiantWrite request) {
        Etudiant entity = new Etudiant();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setEmail(request.email());
        entity.setMatricule(request.matricule());
        entity.setNiveau(request.niveau());
        return entity;
    }

    public static EnseignantDto toDto(Enseignant entity) {
        return new EnseignantDto(entity.getId(), entity.getNom(), entity.getPrenom(),
                entity.getNomComplet(), entity.getEmail(), entity.getGrade(), entity.getDepartement(),
                entity.getMotDePasseHache() != null);
    }

    public static Enseignant toEntity(EnseignantWrite request) {
        Enseignant entity = new Enseignant();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setEmail(request.email());
        entity.setGrade(request.grade());
        entity.setDepartement(request.departement());
        return entity;
    }

    public static EntrepriseDto toDto(Entreprise entity) {
        return new EntrepriseDto(entity.getId(), entity.getRaisonSociale(),
                entity.getSecteurActivite(), entity.getAdresse(), entity.getTelephone(),
                entity.getEmailContact());
    }

    public static Entreprise toEntity(EntrepriseWrite request) {
        Entreprise entity = new Entreprise();
        entity.setRaisonSociale(request.raisonSociale());
        entity.setSecteurActivite(request.secteurActivite());
        entity.setAdresse(request.adresse());
        entity.setTelephone(request.telephone());
        entity.setEmailContact(request.emailContact());
        return entity;
    }

    public static StageDto toDto(Stage entity) {
        return new StageDto(entity.getId(), entity.getSujet(), entity.getDescription(),
                toLocalDate(entity.getDateDebut()), toLocalDate(entity.getDateFin()),
                toLocalDateTime(entity.getDateCreation()), entity.getStatut(),
                entity.getEtudiant().getId(), entity.getEtudiant().getNomComplet(),
                entity.getEntreprise().getId(), entity.getEntreprise().getRaisonSociale(),
                entity.getEncadrant() == null ? null : entity.getEncadrant().getId(),
                entity.getEncadrant() == null ? null : entity.getEncadrant().getNomComplet());
    }

    public static Stage toEntity(StageWrite request) {
        Stage entity = new Stage();
        entity.setSujet(request.sujet());
        entity.setDescription(request.description());
        entity.setDateDebut(toDate(request.dateDebut()));
        entity.setDateFin(toDate(request.dateFin()));
        return entity;
    }

    public static EtapeDto toDto(EtapeStage entity) {
        return new EtapeDto(entity.getId(), entity.getTypeEtape().name(), entity.getOrdre(),
                entity.getStatut().name(), toLocalDateTime(entity.getDateSoumission()),
                toLocalDateTime(entity.getDateValidation()), entity.getCommentaireEncadrant());
    }

    public static DeclarationDto toDto(DeclarationAvancement entity) {
        return new DeclarationDto(entity.getId(), toLocalDateTime(entity.getDateDeclaration()),
                entity.getDescription(), entity.getPourcentageAvancement());
    }

    public static DeclarationAvancement toEntity(DeclarationWrite request) {
        return new DeclarationAvancement(request.description(), request.pourcentageAvancement());
    }

    public static LivrableDto toDto(Livrable entity) {
        return new LivrableDto(entity.getId(), entity.getTitre(), entity.getLien(),
                entity.getDescription(), toLocalDateTime(entity.getDateDepot()),
                entity.getEtape() == null ? null : entity.getEtape().getId(),
                entity.getEtape() == null ? null : entity.getEtape().getTypeEtape().name());
    }

    public static Livrable toEntity(LivrableWrite request) {
        return new Livrable(request.titre(), request.lien(), request.description());
    }

    public static ReunionDto toDto(ReunionSuivi entity) {
        return new ReunionDto(entity.getId(), toLocalDateTime(entity.getDateReunion()),
                entity.getModeReunion(), entity.getLieuOuLien(), entity.getOrdreDuJour(),
                entity.getCompteRendu(), entity.getStatut().name(), entity.getStage().getId());
    }

    public static ReunionSuivi toEntity(ReunionWrite request) {
        ReunionSuivi entity = new ReunionSuivi();
        entity.setDateReunion(toDate(request.dateReunion()));
        entity.setModeReunion(request.modeReunion());
        entity.setLieuOuLien(request.lieuOuLien());
        entity.setOrdreDuJour(request.ordreDuJour());
        return entity;
    }

    public static ObservationDto toDto(Observation entity) {
        return new ObservationDto(entity.getId(), entity.getTypeObservation(), entity.getContenu(),
                toLocalDateTime(entity.getDateObservation()),
                entity.getReunion() == null ? null : entity.getReunion().getId(),
                entity.getAuteur().getNomComplet());
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZONE).toInstant());
    }

    private static Date toDate(LocalDateTime date) {
        return Date.from(date.atZone(ZONE).toInstant());
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : new Date(date.getTime()).toInstant().atZone(ZONE).toLocalDate();
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : new Date(date.getTime()).toInstant().atZone(ZONE).toLocalDateTime();
    }
}
