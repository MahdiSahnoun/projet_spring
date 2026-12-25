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

import Interfaces.ICompteService;
import Interfaces.IEnseignantService;
import jakarta.validation.Valid;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Enseignant;

@Controller
@RequestMapping(value = "/enseignant")
public class EnseignantController {

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private ICompteService compteService;

	@RequestMapping(value = "/index")
	public String index(Model model,
			@RequestParam(name = "page", defaultValue = "0") int p,
			@RequestParam(name = "motCle", defaultValue = "") String mc) {
		int page = Math.max(0, p);
		Page<Enseignant> pg = enseignantService.rechercherEnseignantsParNom(mc, page, ControllerUtils.TAILLE_PAGE);
		if (pg.getTotalPages() > 0 && page >= pg.getTotalPages()) {
			page = pg.getTotalPages() - 1;
			pg = enseignantService.rechercherEnseignantsParNom(mc, page, ControllerUtils.TAILLE_PAGE);
		}
		ControllerUtils.ajouterPaginationAuModele(model, "pageEnseignants", pg, page, mc);
		return "enseignants/liste";
	}

	@RequestMapping(value = "/form", method = RequestMethod.GET)
	public String formEnseignant(Model model) {
		model.addAttribute("enseignant", new Enseignant());
		return "enseignants/form";
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String save(Model model, @Valid Enseignant enseignant, BindingResult bindingResult,
			@RequestParam(name = "motDePasse", defaultValue = "") String motDePasse) {
		if (bindingResult.hasErrors()) {
			return "enseignants/form";
		}
		try {
			Enseignant saved = compteService.creerEnseignant(enseignant, motDePasse);
			model.addAttribute("enseignant", saved);
			return "enseignants/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "enseignants/form";
		}
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET)
	public String edit(Model model, @RequestParam(name = "id") Long id) {
		model.addAttribute("enseignant", enseignantService.consulterEnseignant(id));
		return "enseignants/edit";
	}

	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public String update(Model model, @Valid Enseignant enseignant, BindingResult bindingResult,
			@RequestParam(name = "motDePasse", defaultValue = "") String motDePasse) {
		if (bindingResult.hasErrors()) {
			return "enseignants/edit";
		}
		try {
			Enseignant updated = compteService.modifierEnseignant(enseignant.getId(), enseignant, motDePasse);
			model.addAttribute("enseignant", updated);
			return "enseignants/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "enseignants/edit";
		}
	}

	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public String delete(@RequestParam(name = "id") Long id,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "motCle", defaultValue = "") String motCle,
			RedirectAttributes redirectAttributes) {
		try {
			compteService.supprimerEnseignant(id);
			redirectAttributes.addFlashAttribute("succes", "Enseignant supprimé avec succès.");
		} catch (RegleMetierException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		redirectAttributes.addAttribute("page", page);
		redirectAttributes.addAttribute("motCle", motCle);
		return "redirect:/enseignant/index";
	}
}
