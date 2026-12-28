package spring.jpa.controller;

import org.springframework.data.domain.Page;
import org.springframework.ui.Model;

final class ControllerUtils {

	static final int TAILLE_PAGE = 6;

	private ControllerUtils() {
	}

	static int[] construireTableauPages(Page<?> page) {
		int nbrePages = page.getTotalPages();
		int[] pages = new int[nbrePages];
		for (int i = 0; i < nbrePages; i++) {
			pages[i] = i;
		}
		return pages;
	}

	static void ajouterPaginationAuModele(Model model, String nomAttributPage, Page<?> pg, int pageCourante,
			String motCle) {
		model.addAttribute("pages", construireTableauPages(pg));
		model.addAttribute(nomAttributPage, pg);
		model.addAttribute("pageCourante", pageCourante);
		model.addAttribute("motCle", motCle);
	}
}
