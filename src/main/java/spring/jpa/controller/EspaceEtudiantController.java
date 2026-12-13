package spring.jpa.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Interfaces.IDeclarationAvancementService;
import Interfaces.IEntrepriseService;
import Interfaces.IEtapeStageService;
import Interfaces.IEtudiantService;
import Interfaces.ILivrableService;
import Interfaces.IObservationService;
import Interfaces.IReunionSuiviService;
import Interfaces.IStageService;
import jakarta.validation.Valid;
import spring.jpa.exception.AccesRefuseException;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.DeclarationAvancement;
import spring.jpa.model.Livrable;
import spring.jpa.model.Stage;

@Controller
@RequestMapping(value = "/espace-etudiant")
public class EspaceEtudiantController {

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEntrepriseService entrepriseService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeService;

	@Autowired
	private IDeclarationAvancementService declarationService;

	@Autowired
	private ILivrableService livrableService;

	@Autowired
	private IObservationService observationService;

	@Autowired
	private IReunionSuiviService reunionService;

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(Model model, @RequestParam(name = "etudiantId", required = false) Long etudiantId) {
		chargerModeleEspace(model, etudiantId, new DeclarationAvancement(), new Livrable());
		return "espace-etudiant/index";
	}

	@RequestMapping(value = "/stage/form", method = RequestMethod.GET)
	public String formStage(Model model, @RequestParam(name = "etudiantId") Long etudiantId) {
		model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
		model.addAttribute("etudiantId", etudiantId);
		model.addAttribute("entreprises", entrepriseService.listerEntreprises());
		model.addAttribute("stage", new Stage());
		return "espace-etudiant/formStage";
	}

	@RequestMapping(value = "/stage/save", method = RequestMethod.POST)
	public String saveStage(@RequestParam(name = "etudiantId") Long etudiantId,
			@RequestParam(name = "idEntreprise") Long idEntreprise,
			@Valid @ModelAttribute("stage") Stage stage,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
			model.addAttribute("etudiantId", etudiantId);
			model.addAttribute("entreprises", entrepriseService.listerEntreprises());
			model.addAttribute("idEntreprise", idEntreprise);
			return "espace-etudiant/formStage";
		}
		try {
			stageService.proposerStage(etudiantId, idEntreprise, stage);
			redirectAttributes.addFlashAttribute("succes", "Proposition de stage enregistrée avec succès.");
			return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
		} catch (RegleMetierException ex) {
			model.addAttribute("erreur", ex.getMessage());
			model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
			model.addAttribute("etudiantId", etudiantId);
			model.addAttribute("entreprises", entrepriseService.listerEntreprises());
			model.addAttribute("idEntreprise", idEntreprise);
			return "espace-etudiant/formStage";
		}
	}

	@RequestMapping(value = "/stage/{stageId}/edit", method = RequestMethod.GET)
	public String editStage(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			Model model) {
		Stage stage = stageService.chargerStageDeLEtudiant(stageId, etudiantId);
		model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
		model.addAttribute("etudiantId", etudiantId);
		model.addAttribute("entreprises", entrepriseService.listerEntreprises());
		model.addAttribute("stage", stage);
		return "espace-etudiant/editStage";
	}

	@RequestMapping(value = "/stage/{stageId}/update", method = RequestMethod.POST)
	public String updateStage(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			@RequestParam(name = "idEntreprise") Long idEntreprise,
			@Valid @ModelAttribute("stage") Stage stage,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			stage.setId(stageId);
			model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
			model.addAttribute("etudiantId", etudiantId);
			model.addAttribute("entreprises", entrepriseService.listerEntreprises());
			model.addAttribute("idEntreprise", idEntreprise);
			return "espace-etudiant/editStage";
		}
		try {
			stageService.modifierStagePropose(stageId, etudiantId, idEntreprise, stage);
			redirectAttributes.addFlashAttribute("succes", "Proposition de stage modifiée avec succès.");
			return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			stage.setId(stageId);
			model.addAttribute("erreur", ex.getMessage());
			model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
			model.addAttribute("etudiantId", etudiantId);
			model.addAttribute("entreprises", entrepriseService.listerEntreprises());
			model.addAttribute("idEntreprise", idEntreprise);
			return "espace-etudiant/editStage";
		}
	}

	@RequestMapping(value = "/stage/{stageId}/retirer", method = RequestMethod.POST)
	public String retirerStage(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			RedirectAttributes redirectAttributes) {
		try {
			stageService.retirerProposition(stageId, etudiantId);
			redirectAttributes.addFlashAttribute("succes", "Proposition de stage retirée.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
	}

	@RequestMapping(value = "/etape/{etapeId}/soumettre", method = RequestMethod.POST)
	public String soumettreEtape(@PathVariable("etapeId") Long etapeId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			RedirectAttributes redirectAttributes) {
		try {
			etapeService.soumettreEtape(etapeId, etudiantId);
			redirectAttributes.addFlashAttribute("succes", "Étape soumise pour validation.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
	}

	@RequestMapping(value = "/stage/{stageId}/avancement", method = RequestMethod.POST)
	public String declarerAvancement(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			@Valid @ModelAttribute("nouvelleDeclaration") DeclarationAvancement declaration,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			chargerModeleEspace(model, etudiantId, declaration, new Livrable());
			return "espace-etudiant/index";
		}
		try {
			declarationService.declarerAvancement(stageId, etudiantId, declaration);
			redirectAttributes.addFlashAttribute("succes", "Déclaration d'avancement enregistrée.");
			return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			model.addAttribute("erreur", ex.getMessage());
			chargerModeleEspace(model, etudiantId, declaration, new Livrable());
			return "espace-etudiant/index";
		}
	}

	@RequestMapping(value = "/stage/{stageId}/livrable", method = RequestMethod.POST)
	public String deposerLivrable(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			@RequestParam(name = "etapeId", required = false) Long etapeId,
			@Valid @ModelAttribute("nouveauLivrable") Livrable livrable,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			chargerModeleEspace(model, etudiantId, new DeclarationAvancement(), livrable);
			return "espace-etudiant/index";
		}
		try {
			livrableService.deposerLivrable(stageId, etudiantId, etapeId, livrable);
			redirectAttributes.addFlashAttribute("succes", "Livrable déposé avec succès.");
			return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			model.addAttribute("erreur", ex.getMessage());
			chargerModeleEspace(model, etudiantId, new DeclarationAvancement(), livrable);
			return "espace-etudiant/index";
		}
	}

	@RequestMapping(value = "/livrable/{livrableId}/supprimer", method = RequestMethod.POST)
	public String supprimerLivrable(@PathVariable("livrableId") Long livrableId,
			@RequestParam(name = "etudiantId") Long etudiantId,
			RedirectAttributes redirectAttributes) {
		try {
			livrableService.supprimerLivrable(livrableId, etudiantId);
			redirectAttributes.addFlashAttribute("succes", "Livrable supprimé.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-etudiant?etudiantId=" + etudiantId;
	}

	private void chargerModeleEspace(Model model, Long etudiantId,
			DeclarationAvancement nouvelleDeclaration, Livrable nouveauLivrable) {
		model.addAttribute("etudiants", etudiantService.listerEtudiants());
		model.addAttribute("etudiantId", etudiantId);
		if (etudiantId != null) {
			model.addAttribute("etudiant", etudiantService.consulterEtudiant(etudiantId));
			Optional<Stage> stageOpt = stageService.consulterStageActifDeLEtudiant(etudiantId);
			model.addAttribute("historiqueStages", stageService.consulterHistoriqueStagesDeLEtudiant(etudiantId));
			if (stageOpt.isPresent()) {
				Stage stage = stageOpt.get();
				model.addAttribute("stageActif", stage);
				model.addAttribute("etapes", etapeService.listerEtapesDuStage(stage.getId()));
				model.addAttribute("declarations", declarationService.consulterDeclarations(stage.getId()));
				model.addAttribute("livrables", livrableService.consulterLivrables(stage.getId()));
				model.addAttribute("observations", observationService.consulterObservationsDuStage(stage.getId()));
				model.addAttribute("reunions", reunionService.consulterReunionsDuStage(stage.getId()));
			}
			model.addAttribute("nouvelleDeclaration", nouvelleDeclaration);
			model.addAttribute("nouveauLivrable", nouveauLivrable);
		}
	}
}
