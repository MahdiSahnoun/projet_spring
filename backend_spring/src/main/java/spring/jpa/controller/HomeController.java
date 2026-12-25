package spring.jpa.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import Interfaces.IStatistiqueService;
import spring.jpa.securite.CompteConnecte;
import spring.jpa.securite.Role;

@Controller
public class HomeController {

	@Autowired
	private IStatistiqueService statistiqueService;

	@GetMapping("/")
	public String index(@AuthenticationPrincipal CompteConnecte compte, Model model) {
		// Chaque rôle arrive directement dans son espace.
		if (compte.getRole() == Role.ETUDIANT) return "redirect:/espace-etudiant";
		if (compte.getRole() == Role.ENSEIGNANT) return "redirect:/espace-enseignant";
		model.addAttribute("stats", statistiqueService.calculerStatistiques());
		return "index";
	}
}
