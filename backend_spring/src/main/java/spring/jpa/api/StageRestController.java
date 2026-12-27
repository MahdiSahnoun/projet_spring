package spring.jpa.api;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import Interfaces.IStageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import spring.jpa.api.dto.ApiDtos.AffectationWrite;
import spring.jpa.api.dto.ApiDtos.PageDto;
import spring.jpa.api.dto.ApiDtos.StageDto;
import spring.jpa.api.dto.ApiDtos.StageWrite;
import spring.jpa.api.dto.ApiMapper;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.securite.IdConnecte;

@RestController
@RequestMapping("/api/stages")
@Validated
public class StageRestController {
    private final IStageService stages;

    public StageRestController(IStageService stages) {
        this.stages = stages;
    }

    @GetMapping("/propositions")
    public List<StageDto> propositionsSansEncadrant() {
        return stages.listerPropositionsSansEncadrant().stream().map(ApiMapper::toDto).toList();
    }

    @GetMapping("/recherche")
    public PageDto<StageDto> rechercher(
            @RequestParam(required = false) String sujet,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille) {
        Page<Stage> result = statut == null
                ? stages.rechercherStagesParSujet(sujet == null ? "" : sujet.trim(), page, taille)
                : stages.listerStagesParStatut(statut, page, taille);
        return PageDto.from(result, ApiMapper::toDto);
    }

    @PreAuthorize("@acces.stage(#id)")
    @GetMapping("/{id}")
    public StageDto consulter(@PathVariable Long id) {
        return ApiMapper.toDto(stages.consulterStage(id));
    }

    @PreAuthorize("@acces.etudiant(#idEtudiant)")
    @GetMapping("/etudiant/{idEtudiant}/actif")
    public ResponseEntity<StageDto> stageActif(@PathVariable Long idEtudiant) {
        return stages.consulterStageActifDeLEtudiant(idEtudiant)
                .map(stage -> ResponseEntity.ok(ApiMapper.toDto(stage)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PreAuthorize("@acces.etudiant(#idEtudiant)")
    @GetMapping("/etudiant/{idEtudiant}/historique")
    public List<StageDto> historiqueEtudiant(@PathVariable Long idEtudiant) {
        return stages.consulterHistoriqueStagesDeLEtudiant(idEtudiant).stream()
                .map(ApiMapper::toDto).toList();
    }

    @PreAuthorize("@acces.enseignant(#idEnseignant)")
    @GetMapping("/enseignant/{idEnseignant}")
    public List<StageDto> stagesEncadres(@PathVariable Long idEnseignant) {
        return stages.consulterStagesEncadres(idEnseignant).stream()
                .map(ApiMapper::toDto).toList();
    }

    @PostMapping
    public ResponseEntity<StageDto> proposer(
            @IdConnecte Long etudiantId,
            @RequestParam Long entrepriseId,
            @Valid @RequestBody StageWrite request) {
        Stage saved = stages.proposerStage(etudiantId, entrepriseId, ApiMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    public StageDto modifierProposition(
            @PathVariable Long id,
            @IdConnecte Long etudiantId,
            @RequestParam Long entrepriseId,
            @Valid @RequestBody StageWrite request) {
        return ApiMapper.toDto(stages.modifierStagePropose(
                id, etudiantId, entrepriseId, ApiMapper.toEntity(request)));
    }

    @DeleteMapping("/{id}/proposition")
    public StageDto retirerProposition(@PathVariable Long id, @IdConnecte Long etudiantId) {
        return ApiMapper.toDto(stages.retirerProposition(id, etudiantId));
    }

    @PutMapping("/{id}/encadrant")
    public StageDto affecterEncadrant(
            @PathVariable Long id, @Valid @RequestBody AffectationWrite request) {
        return ApiMapper.toDto(stages.affecterEncadrant(id, request.enseignantId()));
    }

    @PutMapping("/{id}/annulation")
    public StageDto annuler(@PathVariable Long id) {
        return ApiMapper.toDto(stages.annulerStage(id));
    }

    @PutMapping("/{id}/validation")
    public StageDto valider(@PathVariable Long id, @IdConnecte Long enseignantId) {
        return ApiMapper.toDto(stages.validerStage(id, enseignantId));
    }
}
