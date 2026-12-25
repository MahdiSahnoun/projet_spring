package spring.jpa.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import Interfaces.IDeclarationAvancementService;
import Interfaces.IEtapeStageService;
import Interfaces.ILivrableService;
import Interfaces.IObservationService;
import Interfaces.IReunionSuiviService;
import jakarta.validation.Valid;
import spring.jpa.api.dto.ApiDtos.CompteRenduWrite;
import spring.jpa.api.dto.ApiDtos.DeclarationDto;
import spring.jpa.api.dto.ApiDtos.DeclarationWrite;
import spring.jpa.api.dto.ApiDtos.EtapeDecisionWrite;
import spring.jpa.api.dto.ApiDtos.EtapeDto;
import spring.jpa.api.dto.ApiDtos.LivrableDto;
import spring.jpa.api.dto.ApiDtos.LivrableWrite;
import spring.jpa.api.dto.ApiDtos.ObservationDto;
import spring.jpa.api.dto.ApiDtos.ObservationWrite;
import spring.jpa.api.dto.ApiDtos.ReunionDto;
import spring.jpa.api.dto.ApiDtos.ReunionWrite;
import spring.jpa.api.dto.ApiMapper;
import spring.jpa.model.DeclarationAvancement;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.securite.IdConnecte;

@RestController
@RequestMapping("/api")
public class SuiviRestController {
    private final IEtapeStageService etapes;
    private final IDeclarationAvancementService declarations;
    private final ILivrableService livrables;
    private final IReunionSuiviService reunions;
    private final IObservationService observations;

    public SuiviRestController(IEtapeStageService etapes,
                               IDeclarationAvancementService declarations,
                               ILivrableService livrables,
                               IReunionSuiviService reunions,
                               IObservationService observations) {
        this.etapes = etapes;
        this.declarations = declarations;
        this.livrables = livrables;
        this.reunions = reunions;
        this.observations = observations;
    }

    @PreAuthorize("@acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long stageId) {
        return etapes.listerEtapesDuStage(stageId).stream().map(ApiMapper::toDto).toList();
    }

    @PutMapping("/etapes/{id}/soumission")
    public EtapeDto soumettreEtape(@PathVariable Long id, @IdConnecte Long etudiantId) {
        return ApiMapper.toDto(etapes.soumettreEtape(id, etudiantId));
    }

    @PutMapping("/etapes/{id}/validation")
    public EtapeDto validerEtape(@PathVariable Long id, @IdConnecte Long enseignantId,
                                 @Valid @RequestBody EtapeDecisionWrite request) {
        return ApiMapper.toDto(etapes.validerEtape(id, enseignantId, request.commentaire()));
    }

    @PutMapping("/etapes/{id}/revision")
    public EtapeDto demanderRevision(@PathVariable Long id, @IdConnecte Long enseignantId,
                                     @Valid @RequestBody EtapeDecisionWrite request) {
        return ApiMapper.toDto(etapes.demanderRevision(id, enseignantId, request.commentaire()));
    }

    @PreAuthorize("@acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/declarations")
    public List<DeclarationDto> declarations(@PathVariable Long stageId) {
        return declarations.consulterDeclarations(stageId).stream().map(ApiMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/declarations")
    public ResponseEntity<DeclarationDto> declarerAvancement(
            @PathVariable Long stageId, @IdConnecte Long etudiantId,
            @Valid @RequestBody DeclarationWrite request) {
        DeclarationAvancement saved = declarations.declarerAvancement(
                stageId, etudiantId, ApiMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PreAuthorize("@acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long stageId) {
        return livrables.consulterLivrables(stageId).stream().map(ApiMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/livrables")
    public ResponseEntity<LivrableDto> deposerLivrable(
            @PathVariable Long stageId, @IdConnecte Long etudiantId,
            @Valid @RequestBody LivrableWrite request) {
        Livrable saved = livrables.deposerLivrable(stageId, etudiantId, request.etapeId(),
                ApiMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @DeleteMapping("/livrables/{id}")
    public ResponseEntity<Void> supprimerLivrable(
            @PathVariable Long id, @IdConnecte Long etudiantId) {
        livrables.supprimerLivrable(id, etudiantId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("@acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionDto> reunionsDuStage(@PathVariable Long stageId) {
        return reunions.consulterReunionsDuStage(stageId).stream().map(ApiMapper::toDto).toList();
    }

    @PreAuthorize("@acces.enseignant(#enseignantId)")
    @GetMapping("/enseignants/{enseignantId}/reunions-a-venir")
    public List<ReunionDto> reunionsAVenir(@PathVariable Long enseignantId) {
        return reunions.consulterReunionsAVenir(enseignantId).stream().map(ApiMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/reunions")
    public ResponseEntity<ReunionDto> planifierReunion(
            @PathVariable Long stageId, @IdConnecte Long enseignantId,
            @Valid @RequestBody ReunionWrite request) {
        ReunionSuivi saved = reunions.planifierReunion(
                stageId, enseignantId, ApiMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PutMapping("/reunions/{id}")
    public ReunionDto modifierReunion(@PathVariable Long id, @IdConnecte Long enseignantId,
                                      @Valid @RequestBody ReunionWrite request) {
        return ApiMapper.toDto(reunions.modifierReunion(
                id, enseignantId, ApiMapper.toEntity(request)));
    }

    @PutMapping("/reunions/{id}/compte-rendu")
    public ReunionDto enregistrerCompteRendu(
            @PathVariable Long id, @IdConnecte Long enseignantId,
            @Valid @RequestBody CompteRenduWrite request) {
        return ApiMapper.toDto(reunions.enregistrerCompteRendu(
                id, enseignantId, request.compteRendu()));
    }

    @PutMapping("/reunions/{id}/annulation")
    public ReunionDto annulerReunion(@PathVariable Long id, @IdConnecte Long enseignantId) {
        return ApiMapper.toDto(reunions.annulerReunion(id, enseignantId));
    }

    @PreAuthorize("@acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationDto> observations(@PathVariable Long stageId) {
        return observations.consulterObservationsDuStage(stageId).stream()
                .map(ApiMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/observations")
    public ResponseEntity<ObservationDto> ajouterObservation(
            @PathVariable Long stageId, @IdConnecte Long enseignantId,
            @Valid @RequestBody ObservationWrite request) {
        Observation observation = new Observation(request.typeObservation(), request.contenu());
        Observation saved = observations.ajouterObservation(
                stageId, enseignantId, request.reunionId(), observation);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }
}
