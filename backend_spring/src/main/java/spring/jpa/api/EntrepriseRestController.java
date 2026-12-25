package spring.jpa.api;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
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

import Interfaces.IEntrepriseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import spring.jpa.api.dto.ApiDtos.EntrepriseDto;
import spring.jpa.api.dto.ApiDtos.EntrepriseWrite;
import spring.jpa.api.dto.ApiDtos.PageDto;
import spring.jpa.api.dto.ApiMapper;
import spring.jpa.model.Entreprise;

@RestController
@RequestMapping("/api/entreprises")
@Validated
public class EntrepriseRestController {
    private final IEntrepriseService entreprises;

    public EntrepriseRestController(IEntrepriseService entreprises) {
        this.entreprises = entreprises;
    }

    @GetMapping
    public ResponseEntity<?> lister(
            @RequestParam(required = false) String raisonSociale,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille) {
        if (raisonSociale == null || raisonSociale.isBlank()) {
            List<EntrepriseDto> result = entreprises.listerEntreprises().stream()
                    .map(ApiMapper::toDto).toList();
            return ResponseEntity.ok(result);
        }
        Page<Entreprise> result = entreprises.rechercherEntreprisesParRaisonSociale(
                raisonSociale.trim(), page, taille);
        return ResponseEntity.ok(PageDto.from(result, ApiMapper::toDto));
    }

    @GetMapping("/{id}")
    public EntrepriseDto consulter(@PathVariable Long id) {
        return ApiMapper.toDto(entreprises.consulterEntreprise(id));
    }

    @PostMapping
    public ResponseEntity<EntrepriseDto> ajouter(@Valid @RequestBody EntrepriseWrite request) {
        Entreprise saved = entreprises.ajouterEntreprise(ApiMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    public EntrepriseDto modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseWrite request) {
        return ApiMapper.toDto(entreprises.modifierEntreprise(id, ApiMapper.toEntity(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entreprises.supprimerEntreprise(id);
        return ResponseEntity.noContent().build();
    }
}
