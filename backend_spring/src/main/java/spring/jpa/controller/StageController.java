package spring.jpa.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
import spring.jpa.exception.RegleMetierException;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;

@Controller
@RequestMapping(value = "/stage")
public class StageController {

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IEtapeStageService etapeService;

	@Autowired
	private IDeclarationAvancementService declarationService;

	@Autowired
	private ILivrableService livrableService;

	@Autowired
	private IReunionSuiviService reunionService;

	@Autowired
	private IObservationService observationService;

	@RequestMapping(value = "/index")
	public String index(Model model,
			@RequestParam(name = "page", defaultValue = "0") int p,
			@RequestParam(name = "motCle", defaultValue = "") String mc,
			@RequestParam(name = "statut", defaultValue = "TOUS") String statut,
			@RequestParam(name = "sansEncadrant", defaultValue = "false") boolean sansEncadrant) {
		int page = Math.max(0, p);
		Page<Stage> pg;
		if (sansEncadrant) {
			List<Stage> propositions = stageService.listerPropositionsSansEncadrant();
			int start = Math.min(page * ControllerUtils.TAILLE_PAGE, propositions.size());
			int end = Math.min(start + ControllerUtils.TAILLE_PAGE, propositions.size());
			pg = new PageImpl<>(propositions.subList(start, end), PageRequest.of(page, ControllerUtils.TAILLE_PAGE),
					propositions.size());
		} else if ("TOUS".equals(statut)) {
			pg = stageService.rechercherStagesParSujet(mc, page, ControllerUtils.TAILLE_PAGE);
			if (pg.getTotalPages() > 0 && page >= pg.getTotalPages()) {
				page = pg.getTotalPages() - 1;
				pg = stageService.rechercherStagesParSujet(mc, page, ControllerUtils.TAILLE_PAGE);
			}
		} else {
			StatutStage statutStage = StatutStage.valueOf(statut);
			pg = stageService.listerStagesParStatut(statutStage, page, ControllerUtils.TAILLE_PAGE);
			if (pg.getTotalPages() > 0 && page >= pg.getTotalPages()) {
				page = pg.getTotalPages() - 1;
				pg = stageService.listerStagesParStatut(statutStage, page, ControllerUtils.TAILLE_PAGE);
			}
		}

		ControllerUtils.ajouterPaginationAuModele(model, "pageStages", pg, page, mc);
		model.addAttribute("statut", statut);
		model.addAttribute("sansEncadrant", sansEncadrant);
		model.addAttribute("statuts", StatutStage.values());
		return "stages/liste";
	}

	@RequestMapping(value = "/details", method = RequestMethod.GET)
	public String details(Model model, @RequestParam(name = "id") Long id) {
		Stage stage = stageService.consulterStage(id);
		model.addAttribute("stage", stage);
		model.addAttribute("etapes", etapeService.listerEtapesDuStage(id));
		model.addAttribute("declarations", declarationService.consulterDeclarations(id));
		model.addAttribute("livrables", livrableService.consulterLivrables(id));
		model.addAttribute("reunions", reunionService.consulterReunionsDuStage(id));
		model.addAttribute("observations", observationService.consulterObservationsDuStage(id));
		return "stages/details";
	}

	@RequestMapping(value = "/affecter", method = RequestMethod.GET)
	public String formAffecter(Model model, @RequestParam(name = "id") Long id) {
		model.addAttribute("stage", stageService.consulterStage(id));
		model.addAttribute("enseignants", enseignantService.listerEnseignants());
		return "stages/affecter";
	}

	@RequestMapping(value = "/affecter", method = RequestMethod.POST)
	public String affecter(@RequestParam(name = "idStage") Long idStage,
			@RequestParam(name = "idEnseignant") Long idEnseignant,
			RedirectAttributes redirectAttributes) {
		try {
			stageService.affecterEncadrant(idStage, idEnseignant);
			redirectAttributes.addFlashAttribute("succes", "Encadrant affecté avec succès.");
		} catch (RegleMetierException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/stage/index";
	}

	@RequestMapping(value = "/annuler", method = RequestMethod.POST)
	public String annuler(@RequestParam(name = "id") Long id, RedirectAttributes redirectAttributes) {
		try {
			stageService.annulerStage(id);
			redirectAttributes.addFlashAttribute("succes", "Stage annulé avec succès.");
		} catch (RegleMetierException ex) {
			redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
		}
		return "redirect:/stage/index";
	}
}
