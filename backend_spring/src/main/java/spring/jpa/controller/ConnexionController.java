package spring.jpa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import spring.jpa.securite.CompteConnecte;

@Controller
public class ConnexionController {

	@GetMapping("/login")
	public String connexion(@AuthenticationPrincipal CompteConnecte compte) {
		return compte == null ? "connexion" : "redirect:/";
	}

	/** Cible des refus de Spring Security, quelle que soit la méthode HTTP d'origine. */
	@RequestMapping("/acces-refuse")
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public String accesRefuse(Model model) {
		model.addAttribute("titreErreur", "Accès refusé");
		model.addAttribute("messageErreur", "Votre rôle ne permet pas d'ouvrir cette page.");
		return "error-metier";
	}
}
