package spring.jpa.controller;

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
import Interfaces.IEnseignantService;
import Interfaces.IEtapeStageService;
import Interfaces.ILivrableService;
import Interfaces.IObservationService;
import Interfaces.IReunionSuiviService;
import Interfaces.IStageService;
import jakarta.validation.Valid;
import spring.jpa.exception.AccesRefuseException;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.ModeReunion;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Stage;
import spring.jpa.model.TypeObservation;

@Controller
@RequestMapping(value = "/espace-enseignant")
public class EspaceEnseignantController {

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeService;

	@Autowired
	private IReunionSuiviService reunionService;

	@Autowired
	private IObservationService observationService;

	@Autowired
	private IDeclarationAvancementService declarationService;

	@Autowired
	private ILivrableService livrableService;

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(Model model, @RequestParam(name = "enseignantId", required = false) Long enseignantId) {
		model.addAttribute("enseignants", enseignantService.listerEnseignants());
		model.addAttribute("enseignantId", enseignantId);
		if (enseignantId != null) {
			model.addAttribute("enseignant", enseignantService.consulterEnseignant(enseignantId));
			model.addAttribute("etudiantsAffectes", enseignantService.consulterEtudiantsAffectes(enseignantId));
			model.addAttribute("stagesEncadres", stageService.consulterStagesEncadres(enseignantId));
			model.addAttribute("reunionsAVenir", reunionService.consulterReunionsAVenir(enseignantId));
		}
		return "espace-enseignant/index";
	}

	@RequestMapping(value = "/stage/{stageId}", method = RequestMethod.GET)
	public String detailStage(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			Model model) {
		chargerModeleStage(model, stageId, enseignantId, new ReunionSuivi(), new Observation());
		return "espace-enseignant/stage";
	}

	@RequestMapping(value = "/stage/{stageId}/valider", method = RequestMethod.POST)
	public String validerStage(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			RedirectAttributes redirectAttributes) {
		try {
			stageService.validerStage(stageId, enseignantId);
			redirectAttributes.addFlashAttribute("succes", "Stage validé définitivement.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
	}

	@RequestMapping(value = "/etape/{etapeId}/valider", method = RequestMethod.POST)
	public String validerEtape(@PathVariable("etapeId") Long etapeId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@RequestParam(name = "commentaire", required = false, defaultValue = "") String commentaire,
			RedirectAttributes redirectAttributes) {
		try {
			etapeService.validerEtape(etapeId, enseignantId, commentaire);
			redirectAttributes.addFlashAttribute("succes", "Étape validée avec succès.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
	}

	@RequestMapping(value = "/etape/{etapeId}/reviser", method = RequestMethod.POST)
	public String demanderRevision(@PathVariable("etapeId") Long etapeId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@RequestParam(name = "commentaire", required = false, defaultValue = "") String commentaire,
			RedirectAttributes redirectAttributes) {
		try {
			etapeService.demanderRevision(etapeId, enseignantId, commentaire);
			redirectAttributes.addFlashAttribute("succes", "Demande de révision enregistrée.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
	}

	@RequestMapping(value = "/stage/{stageId}/reunion/planifier", method = RequestMethod.POST)
	public String planifierReunion(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@Valid @ModelAttribute("nouvelleReunion") ReunionSuivi reunion,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			chargerModeleStage(model, stageId, enseignantId, reunion, new Observation());
			return "espace-enseignant/stage";
		}
		try {
			reunionService.planifierReunion(stageId, enseignantId, reunion);
			redirectAttributes.addFlashAttribute("succes", "Réunion planifiée avec succès.");
			return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			model.addAttribute("erreur", ex.getMessage());
			chargerModeleStage(model, stageId, enseignantId, reunion, new Observation());
			return "espace-enseignant/stage";
		}
	}

	@RequestMapping(value = "/reunion/{reunionId}/edit", method = RequestMethod.GET)
	public String editReunion(@PathVariable("reunionId") Long reunionId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			Model model) {
		stageService.chargerStageDeLEncadrant(stageId, enseignantId);
		ReunionSuivi reunion = reunionService.consulterReunionsDuStage(stageId).stream()
				.filter(r -> r.getId().equals(reunionId))
				.findFirst()
				.orElseThrow(() -> new RegleMetierException("Réunion introuvable pour ce stage."));
		model.addAttribute("reunion", reunion);
		model.addAttribute("stageId", stageId);
		model.addAttribute("enseignantId", enseignantId);
		model.addAttribute("modesReunion", ModeReunion.values());
		return "espace-enseignant/editReunion";
	}

	@RequestMapping(value = "/reunion/{reunionId}/update", method = RequestMethod.POST)
	public String updateReunion(@PathVariable("reunionId") Long reunionId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@Valid @ModelAttribute("reunion") ReunionSuivi reunion,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("stageId", stageId);
			model.addAttribute("enseignantId", enseignantId);
			model.addAttribute("modesReunion", ModeReunion.values());
			return "espace-enseignant/editReunion";
		}
		try {
			reunionService.modifierReunion(reunionId, enseignantId, reunion);
			redirectAttributes.addFlashAttribute("succes", "Réunion modifiée avec succès.");
			return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			model.addAttribute("erreur", ex.getMessage());
			model.addAttribute("stageId", stageId);
			model.addAttribute("enseignantId", enseignantId);
			model.addAttribute("modesReunion", ModeReunion.values());
			return "espace-enseignant/editReunion";
		}
	}

	@RequestMapping(value = "/reunion/{reunionId}/compte-rendu", method = RequestMethod.POST)
	public String enregistrerCompteRendu(@PathVariable("reunionId") Long reunionId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@RequestParam(name = "compteRendu") String compteRendu,
			RedirectAttributes redirectAttributes) {
		try {
			reunionService.enregistrerCompteRendu(reunionId, enseignantId, compteRendu);
			redirectAttributes.addFlashAttribute("succes", "Compte rendu enregistré.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
	}

	@RequestMapping(value = "/reunion/{reunionId}/annuler", method = RequestMethod.POST)
	public String annulerReunion(@PathVariable("reunionId") Long reunionId,
			@RequestParam(name = "stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			RedirectAttributes redirectAttributes) {
		try {
			reunionService.annulerReunion(reunionId, enseignantId);
			redirectAttributes.addFlashAttribute("succes", "Réunion annulée.");
		} catch (RegleMetierException | AccesRefuseException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
	}

	@RequestMapping(value = "/stage/{stageId}/observation/ajouter", method = RequestMethod.POST)
	public String ajouterObservation(@PathVariable("stageId") Long stageId,
			@RequestParam(name = "enseignantId") Long enseignantId,
			@RequestParam(name = "reunionId", required = false) Long reunionId,
			@Valid @ModelAttribute("nouvelleObservation") Observation observation,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			chargerModeleStage(model, stageId, enseignantId, new ReunionSuivi(), observation);
			return "espace-enseignant/stage";
		}
		try {
			observationService.ajouterObservation(stageId, enseignantId, reunionId, observation);
			redirectAttributes.addFlashAttribute("succes", "Observation ajoutée avec succès.");
			return "redirect:/espace-enseignant/stage/" + stageId + "?enseignantId=" + enseignantId;
		} catch (RegleMetierException | AccesRefuseException ex) {
			model.addAttribute("erreur", ex.getMessage());
			chargerModeleStage(model, stageId, enseignantId, new ReunionSuivi(), observation);
			return "espace-enseignant/stage";
		}
	}

	private void chargerModeleStage(Model model, Long stageId, Long enseignantId,
			ReunionSuivi nouvelleReunion, Observation nouvelleObservation) {
		Stage stage = stageService.chargerStageDeLEncadrant(stageId, enseignantId);
		model.addAttribute("enseignantId", enseignantId);
		model.addAttribute("stage", stage);
		model.addAttribute("etapes", etapeService.listerEtapesDuStage(stageId));
		model.addAttribute("reunions", reunionService.consulterReunionsDuStage(stageId));
		model.addAttribute("observations", observationService.consulterObservationsDuStage(stageId));
		model.addAttribute("declarations", declarationService.consulterDeclarations(stageId));
		model.addAttribute("livrables", livrableService.consulterLivrables(stageId));
		model.addAttribute("modesReunion", ModeReunion.values());
		model.addAttribute("typesObservation", TypeObservation.values());
		model.addAttribute("nouvelleReunion", nouvelleReunion);
		model.addAttribute("nouvelleObservation", nouvelleObservation);
	}
}
