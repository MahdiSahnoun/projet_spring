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
import Interfaces.IEtudiantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import spring.jpa.api.dto.ApiDtos.EtudiantDto;
import spring.jpa.api.dto.ApiDtos.EtudiantWrite;
import spring.jpa.api.dto.ApiDtos.PageDto;
import spring.jpa.api.dto.ApiMapper;
import spring.jpa.model.Etudiant;

@RestController
@RequestMapping("/api/etudiants")
@Validated
public class EtudiantRestController {
    private final IEtudiantService etudiants;
    private final ICompteService comptes;

    public EtudiantRestController(IEtudiantService etudiants, ICompteService comptes) {
        this.comptes = comptes;
        this.etudiants = etudiants;
    }

    @GetMapping
    public ResponseEntity<?> lister(
            @RequestParam(required = false) String nom,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille) {
        if (nom == null || nom.isBlank()) {
            List<EtudiantDto> result = etudiants.listerEtudiants().stream().map(ApiMapper::toDto).toList();
            return ResponseEntity.ok(result);
        }
        Page<Etudiant> result = etudiants.rechercherEtudiantsParNom(nom.trim(), page, taille);
        return ResponseEntity.ok(PageDto.from(result, ApiMapper::toDto));
    }

    @PreAuthorize("@acces.etudiant(#id)")
    @GetMapping("/{id}")
    public EtudiantDto consulter(@PathVariable Long id) {
        return ApiMapper.toDto(etudiants.consulterEtudiant(id));
    }

    @PostMapping
    public ResponseEntity<EtudiantDto> ajouter(@Valid @RequestBody EtudiantWrite request) {
        Etudiant saved = comptes.creerEtudiant(ApiMapper.toEntity(request), request.motDePasse());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    public EtudiantDto modifier(@PathVariable Long id, @Valid @RequestBody EtudiantWrite request) {
        return ApiMapper.toDto(comptes.modifierEtudiant(
                id, ApiMapper.toEntity(request), request.motDePasse()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        comptes.supprimerEtudiant(id);
        return ResponseEntity.noContent().build();
    }
}
