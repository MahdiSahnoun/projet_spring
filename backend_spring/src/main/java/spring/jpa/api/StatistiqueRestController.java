package spring.jpa.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Interfaces.IStatistiqueService;
import spring.jpa.service.StatistiquesStages;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueRestController {
    private final IStatistiqueService statistiques;

    public StatistiqueRestController(IStatistiqueService statistiques) {
        this.statistiques = statistiques;
    }

    @GetMapping
    public StatistiquesStages consulter() {
        return statistiques.calculerStatistiques();
    }
}
