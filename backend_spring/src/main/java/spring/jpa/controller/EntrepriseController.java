package spring.jpa.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Interfaces.IEntrepriseService;
import jakarta.validation.Valid;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Entreprise;

@Controller
@RequestMapping(value = "/entreprise")
public class EntrepriseController {

	@Autowired
	private IEntrepriseService entrepriseService;

	@RequestMapping(value = "/index")
	public String index(Model model,
			@RequestParam(name = "page", defaultValue = "0") int p,
			@RequestParam(name = "motCle", defaultValue = "") String mc) {
		int page = Math.max(0, p);
		Page<Entreprise> pg = entrepriseService.rechercherEntreprisesParRaisonSociale(mc, page,
				ControllerUtils.TAILLE_PAGE);
		if (pg.getTotalPages() > 0 && page >= pg.getTotalPages()) {
			page = pg.getTotalPages() - 1;
			pg = entrepriseService.rechercherEntreprisesParRaisonSociale(mc, page, ControllerUtils.TAILLE_PAGE);
		}
		ControllerUtils.ajouterPaginationAuModele(model, "pageEntreprises", pg, page, mc);
		return "entreprises/liste";
	}

	@RequestMapping(value = "/form", method = RequestMethod.GET)
	public String formEntreprise(Model model) {
		model.addAttribute("entreprise", new Entreprise());
		return "entreprises/form";
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String save(Model model, @Valid Entreprise entreprise, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "entreprises/form";
		}
		try {
			Entreprise saved = entrepriseService.ajouterEntreprise(entreprise);
			model.addAttribute("entreprise", saved);
			return "entreprises/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "entreprises/form";
		}
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET)
	public String edit(Model model, @RequestParam(name = "id") Long id) {
		model.addAttribute("entreprise", entrepriseService.consulterEntreprise(id));
		return "entreprises/edit";
	}

	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public String update(Model model, @Valid Entreprise entreprise, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "entreprises/edit";
		}
		try {
			Entreprise updated = entrepriseService.modifierEntreprise(entreprise.getId(), entreprise);
			model.addAttribute("entreprise", updated);
			return "entreprises/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "entreprises/edit";
		}
	}

	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public String delete(@RequestParam(name = "id") Long id,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "motCle", defaultValue = "") String motCle,
			RedirectAttributes redirectAttributes) {
		try {
			entrepriseService.supprimerEntreprise(id);
			redirectAttributes.addFlashAttribute("succes", "Entreprise supprimée avec succès.");
		} catch (RegleMetierException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		redirectAttributes.addAttribute("page", page);
		redirectAttributes.addAttribute("motCle", motCle);
		return "redirect:/entreprise/index";
	}
}
