package spring.jpa.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import Interfaces.IStatistiqueService;

@Controller
public class HomeController {

	@Autowired
	private IStatistiqueService statistiqueService;

	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("stats", statistiqueService.calculerStatistiques());
		return "index";
	}
}
