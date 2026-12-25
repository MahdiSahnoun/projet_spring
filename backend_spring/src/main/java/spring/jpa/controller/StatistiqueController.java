package spring.jpa.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import Interfaces.IStatistiqueService;

@Controller
@RequestMapping(value = "/statistiques")
public class StatistiqueController {

	@Autowired
	private IStatistiqueService statistiqueService;

	@RequestMapping(value = { "", "/" })
	public String index(Model model) {
		model.addAttribute("stats", statistiqueService.calculerStatistiques());
		return "statistiques/index";
	}
}
