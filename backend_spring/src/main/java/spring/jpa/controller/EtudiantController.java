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
import Interfaces.IEtudiantService;
import jakarta.validation.Valid;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Etudiant;

@Controller
@RequestMapping(value = "/etudiant")
public class EtudiantController {

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private ICompteService compteService;

	@RequestMapping(value = "/index")
	public String index(Model model,
			@RequestParam(name = "page", defaultValue = "0") int p,
			@RequestParam(name = "motCle", defaultValue = "") String mc) {
		int page = Math.max(0, p);
		Page<Etudiant> pg = etudiantService.rechercherEtudiantsParNom(mc, page, ControllerUtils.TAILLE_PAGE);
		if (pg.getTotalPages() > 0 && page >= pg.getTotalPages()) {
			page = pg.getTotalPages() - 1;
			pg = etudiantService.rechercherEtudiantsParNom(mc, page, ControllerUtils.TAILLE_PAGE);
		}
		ControllerUtils.ajouterPaginationAuModele(model, "pageEtudiants", pg, page, mc);
		return "etudiants/liste";
	}

	@RequestMapping(value = "/form", method = RequestMethod.GET)
	public String formEtudiant(Model model) {
		model.addAttribute("etudiant", new Etudiant());
		return "etudiants/form";
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String save(Model model, @Valid Etudiant etudiant, BindingResult bindingResult,
			@RequestParam(name = "motDePasse", defaultValue = "") String motDePasse) {
		if (bindingResult.hasErrors()) {
			return "etudiants/form";
		}
		try {
			Etudiant saved = compteService.creerEtudiant(etudiant, motDePasse);
			model.addAttribute("etudiant", saved);
			return "etudiants/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "etudiants/form";
		}
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET)
	public String edit(Model model, @RequestParam(name = "id") Long id) {
		model.addAttribute("etudiant", etudiantService.consulterEtudiant(id));
		return "etudiants/edit";
	}

	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public String update(Model model, @Valid Etudiant etudiant, BindingResult bindingResult,
			@RequestParam(name = "motDePasse", defaultValue = "") String motDePasse) {
		if (bindingResult.hasErrors()) {
			return "etudiants/edit";
		}
		try {
			Etudiant updated = compteService.modifierEtudiant(etudiant.getId(), etudiant, motDePasse);
			model.addAttribute("etudiant", updated);
			return "etudiants/confirmation";
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			return "etudiants/edit";
		}
	}

	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public String delete(@RequestParam(name = "id") Long id,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "motCle", defaultValue = "") String motCle,
			RedirectAttributes redirectAttributes) {
		try {
			compteService.supprimerEtudiant(id);
			redirectAttributes.addFlashAttribute("succes", "Étudiant supprimé avec succès.");
		} catch (RegleMetierException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		redirectAttributes.addAttribute("page", page);
		redirectAttributes.addAttribute("motCle", motCle);
		return "redirect:/etudiant/index";
	}
}
