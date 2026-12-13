package spring.jpa.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import Interfaces.IEnseignantService;
import Interfaces.IEntrepriseService;
import Interfaces.IEtudiantService;
import Interfaces.IStageService;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.Etudiant;
import spring.jpa.model.ModeReunion;
import spring.jpa.model.Stage;
import spring.jpa.model.TypeObservation;

@SpringBootTest
@Transactional
class SsrControllersIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IEntrepriseService entrepriseService;

	@Autowired
	private IStageService stageService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
	}

	@Test
	void accueilEtStatistiquesDoiventRendreAvecLayout() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(view().name("index"))
				.andExpect(content().string(containsString("Gestion des stages et du suivi des étudiants")));

		mockMvc.perform(get("/statistiques"))
				.andExpect(status().isOk())
				.andExpect(view().name("statistiques/index"))
				.andExpect(content().string(containsString("Statistiques globales des stages")));
	}

	@Test
	void crudEtudiantValidationEtConfirmation() throws Exception {
		// Validation échoue si champs vides
		mockMvc.perform(post("/etudiant/save")
				.param("matricule", "")
				.param("nom", "")
				.param("prenom", "")
				.param("email", "invalide"))
				.andExpect(status().isOk())
				.andExpect(view().name("etudiants/form"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "matricule", "nom", "prenom", "email"));

		// Création valide -> vue confirmation
		mockMvc.perform(post("/etudiant/save")
				.param("matricule", "ETU-100")
				.param("nom", "BenAli")
				.param("prenom", "Sami")
				.param("email", "sami.benali@iit.tn")
				.param("niveau", "3ème année GL"))
				.andExpect(status().isOk())
				.andExpect(view().name("etudiants/confirmation"))
				.andExpect(content().string(containsString("ETU-100")));

		// Liste paginée + recherche
		mockMvc.perform(get("/etudiant/index").param("motCle", "BenAli"))
				.andExpect(status().isOk())
				.andExpect(view().name("etudiants/liste"))
				.andExpect(content().string(containsString("sami.benali@iit.tn")));
	}

	@Test
	void crudEnseignantEtEntreprise() throws Exception {
		mockMvc.perform(post("/enseignant/save")
				.param("nom", "Zayani")
				.param("prenom", "Mohamed")
				.param("email", "m.zayani@iit.tn")
				.param("grade", "Maître Assistant")
				.param("departement", "Informatique"))
				.andExpect(status().isOk())
				.andExpect(view().name("enseignants/confirmation"));

		mockMvc.perform(post("/entreprise/save")
				.param("raisonSociale", "TechCorp")
				.param("secteurActivite", "IT")
				.param("adresse", "Sfax")
				.param("telephone", "74000000")
				.param("emailContact", "contact@techcorp.tn"))
				.andExpect(status().isOk())
				.andExpect(view().name("entreprises/confirmation"));

		mockMvc.perform(get("/enseignant/index"))
				.andExpect(status().isOk())
				.andExpect(view().name("enseignants/liste"));

		mockMvc.perform(get("/entreprise/index"))
				.andExpect(status().isOk())
				.andExpect(view().name("entreprises/liste"));
	}

	@Test
	void workflowCompletEtudiantAdminEnseignant() throws Exception {
		Etudiant etudiant = etudiantService.ajouterEtudiant(
				new Etudiant("Trabelsi", "Amira", "amira@iit.tn", "ETU-202", "3ème GL"));
		Enseignant enseignant = enseignantService.ajouterEnseignant(
				new Enseignant("Khelifi", "Nadia", "nadia@iit.tn", "Professeur", "Informatique"));
		Entreprise entreprise = entrepriseService.ajouterEntreprise(
				new Entreprise("SoftSolutions", "Logiciels", "Tunis", "71000000", "rh@soft.tn"));

		// Étudiant propose un stage via formulaire SSR
		mockMvc.perform(post("/espace-etudiant/stage/save")
				.param("etudiantId", etudiant.getId().toString())
				.param("idEntreprise", entreprise.getId().toString())
				.param("sujet", "Développement plateforme Spring Boot")
				.param("description", "Application de suivi")
				.param("dateDebut", "2027-02-01")
				.param("dateFin", "2027-06-01"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/espace-etudiant*"));

		Stage stage = stageService.consulterStageActifDeLEtudiant(etudiant.getId()).orElseThrow();

		// Admin filtre les stages (radio statut + checkbox sansEncadrant)
		mockMvc.perform(get("/stage/index").param("sansEncadrant", "true"))
				.andExpect(status().isOk())
				.andExpect(view().name("stages/liste"))
				.andExpect(content().string(containsString("Développement plateforme Spring Boot")));

		// Admin affecte un encadrant
		mockMvc.perform(post("/stage/affecter")
				.param("idStage", stage.getId().toString())
				.param("idEnseignant", enseignant.getId().toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/stage/index*"));

		// Étudiant soumet la première étape, déclare un avancement et dépose un livrable
		Long premiereEtapeId = stageService.consulterStage(stage.getId()).getEtapes().get(0).getId();

		mockMvc.perform(post("/espace-etudiant/etape/" + premiereEtapeId + "/soumettre")
				.param("etudiantId", etudiant.getId().toString()))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/espace-etudiant/stage/" + stage.getId() + "/avancement")
				.param("etudiantId", etudiant.getId().toString())
				.param("pourcentageAvancement", "25")
				.param("description", "Cahier des charges rédigé"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/espace-etudiant/stage/" + stage.getId() + "/livrable")
				.param("etudiantId", etudiant.getId().toString())
				.param("etapeId", premiereEtapeId.toString())
				.param("titre", "Cahier des charges v1")
				.param("lien", "https://example.com/cdc.pdf")
				.param("description", "Version initiale"))
				.andExpect(status().is3xxRedirection());

		// Enseignant consulte son espace et le détail du stage
		mockMvc.perform(get("/espace-enseignant")
				.param("enseignantId", enseignant.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(view().name("espace-enseignant/index"))
				.andExpect(content().string(containsString("Trabelsi")));

		mockMvc.perform(get("/espace-enseignant/stage/" + stage.getId())
				.param("enseignantId", enseignant.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(view().name("espace-enseignant/stage"));

		// Enseignant valide l'étape, planifie une réunion et ajoute une observation
		mockMvc.perform(post("/espace-enseignant/etape/" + premiereEtapeId + "/valider")
				.param("stageId", stage.getId().toString())
				.param("enseignantId", enseignant.getId().toString())
				.param("commentaire", "Très bon travail"))
				.andExpect(status().is3xxRedirection());

		String futureDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm")
				.format(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000));

		mockMvc.perform(post("/espace-enseignant/stage/" + stage.getId() + "/reunion/planifier")
				.param("enseignantId", enseignant.getId().toString())
				.param("dateReunion", futureDate)
				.param("modeReunion", ModeReunion.DISTANCIEL.name())
				.param("lieuOuLien", "https://meet.jit.si/stage1")
				.param("ordreDuJour", "Point sur la conception"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(post("/espace-enseignant/stage/" + stage.getId() + "/observation/ajouter")
				.param("enseignantId", enseignant.getId().toString())
				.param("typeObservation", TypeObservation.RECOMMANDATION.name())
				.param("contenu", "Compléter les diagrammes UML"))
				.andExpect(status().is3xxRedirection());

		// Vérifier rendu final des pages de consultation
		mockMvc.perform(get("/stage/details").param("id", stage.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(view().name("stages/details"))
				.andExpect(content().string(containsString("Très bon travail")))
				.andExpect(content().string(containsString("Compléter les diagrammes UML")));

		mockMvc.perform(get("/espace-etudiant").param("etudiantId", etudiant.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(view().name("espace-etudiant/index"))
				.andExpect(content().string(containsString("Cahier des charges v1")));
	}
}
