package spring.jpa.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;

import spring.jpa.exception.AccesRefuseException;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;

@ControllerAdvice(basePackages = "spring.jpa.controller")
public class GlobalExceptionHandler {

	/** L'empreinte du mot de passe ne peut jamais venir d'un formulaire. */
	@InitBinder
	public void protegerMotDePasse(WebDataBinder binder) {
		binder.setDisallowedFields("motDePasseHache", "*.motDePasseHache");
	}

	@ExceptionHandler(RessourceIntrouvableException.class)
	public String handleNotFound(RessourceIntrouvableException ex, Model model) {
		model.addAttribute("titreErreur", "Ressource introuvable");
		model.addAttribute("messageErreur", ex.getMessage());
		return "error-metier";
	}

	@ExceptionHandler(AccesRefuseException.class)
	public String handleAccesRefuse(AccesRefuseException ex, Model model) {
		model.addAttribute("titreErreur", "Accès refusé");
		model.addAttribute("messageErreur", ex.getMessage());
		return "error-metier";
	}

	@ExceptionHandler(RegleMetierException.class)
	public String handleRegleMetier(RegleMetierException ex, Model model) {
		model.addAttribute("titreErreur", "Opération impossible");
		model.addAttribute("messageErreur", ex.getMessage());
		return "error-metier";
	}
}
