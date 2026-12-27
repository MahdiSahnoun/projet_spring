package spring.jpa.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.jpa.api.dto.ApiDtos.CompteDto;
import spring.jpa.securite.CompteConnecte;

/** La connexion et la déconnexion sont traitées par Spring Security (SecurityConfig). */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    /** Compte de la session en cours, ou 204 pour un visiteur. */
    @GetMapping("/moi")
    public ResponseEntity<CompteDto> moi(@AuthenticationPrincipal CompteConnecte compte) {
        return compte == null ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(CompteDto.de(compte));
    }
}
