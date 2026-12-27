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

import Interfaces.ICompteService;
import Interfaces.IEnseignantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import spring.jpa.api.dto.ApiDtos.EnseignantDto;
import spring.jpa.api.dto.ApiDtos.EnseignantWrite;
import spring.jpa.api.dto.ApiDtos.EtudiantDto;
import spring.jpa.api.dto.ApiDtos.PageDto;
import spring.jpa.api.dto.ApiMapper;
import spring.jpa.model.Enseignant;

@RestController
@RequestMapping("/api/enseignants")
@Validated
public class EnseignantRestController {
    private final IEnseignantService enseignants;
    private final ICompteService comptes;

    public EnseignantRestController(IEnseignantService enseignants, ICompteService comptes) {
        this.comptes = comptes;
        this.enseignants = enseignants;
    }

    @GetMapping
    public ResponseEntity<?> lister(
            @RequestParam(required = false) String nom,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille) {
        if (nom == null || nom.isBlank()) {
            List<EnseignantDto> result = enseignants.listerEnseignants().stream()
                    .map(ApiMapper::toDto).toList();
            return ResponseEntity.ok(result);
        }
        Page<Enseignant> result = enseignants.rechercherEnseignantsParNom(nom.trim(), page, taille);
        return ResponseEntity.ok(PageDto.from(result, ApiMapper::toDto));
    }

    @PreAuthorize("@acces.enseignant(#id)")
    @GetMapping("/{id}")
    public EnseignantDto consulter(@PathVariable Long id) {
        return ApiMapper.toDto(enseignants.consulterEnseignant(id));
    }

    @PreAuthorize("@acces.enseignant(#id)")
    @GetMapping("/{id}/etudiants")
    public List<EtudiantDto> etudiantsAffectes(@PathVariable Long id) {
        return enseignants.consulterEtudiantsAffectes(id).stream().map(ApiMapper::toDto).toList();
    }

    @PostMapping
    public ResponseEntity<EnseignantDto> ajouter(@Valid @RequestBody EnseignantWrite request) {
        Enseignant saved = comptes.creerEnseignant(ApiMapper.toEntity(request), request.motDePasse());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    public EnseignantDto modifier(@PathVariable Long id, @Valid @RequestBody EnseignantWrite request) {
        return ApiMapper.toDto(comptes.modifierEnseignant(
                id, ApiMapper.toEntity(request), request.motDePasse()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        comptes.supprimerEnseignant(id);
        return ResponseEntity.noContent().build();
    }
}
