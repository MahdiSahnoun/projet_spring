package spring.jpa.securite;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import Interfaces.ICompteService;
import Interfaces.IEntrepriseService;
import Interfaces.IStageService;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;

/** Connexion réelle (email et mot de passe) et droits de chaque rôle. */
@SpringBootTest
@Transactional
class SecuriteIntegrationTest {

	private static final String MDP = "motdepasse1";
	private static final long JOUR = 24L * 3600 * 1000;
	private static final String STAGE_JSON = """
			{"sujet":"Un autre sujet","dateDebut":"2027-02-01","dateFin":"2027-06-01"}""";

	@Autowired private WebApplicationContext contexte;
	@Autowired private ICompteService comptes;
	@Autowired private IEntrepriseService entreprises;
	@Autowired private IStageService stages;

	private MockMvc mvc;
	private Etudiant amira;
	private Etudiant sami;
	private Enseignant nadia;
	private Enseignant karim;
	private Entreprise entreprise;
	private Stage stageAmira;

	@BeforeEach
	void preparer() {
		mvc = MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
		amira = comptes.creerEtudiant(new Etudiant("Trabelsi", "Amira", "amira@t.tn", "E1", "3GL"), MDP);
		sami = comptes.creerEtudiant(new Etudiant("Ben Ali", "Sami", "sami@t.tn", "E2", "3GL"), MDP);
		nadia = comptes.creerEnseignant(new Enseignant("Khelifi", "Nadia", "nadia@t.tn", null, null), MDP);
		karim = comptes.creerEnseignant(new Enseignant("Zayani", "Karim", "karim@t.tn", null, null), MDP);
		entreprise = entreprises.ajouterEntreprise(new Entreprise("Soft", "IT", "Sfax", "74", "a@soft.tn"));
		stageAmira = stages.proposerStage(amira.getId(), entreprise.getId(), new Stage("Sujet d'Amira", null,
				new Date(System.currentTimeMillis() + JOUR), new Date(System.currentTimeMillis() + 90 * JOUR)));
		stages.affecterEncadrant(stageAmira.getId(), nadia.getId());
	}

	private MockHttpSession connecter(String email, String motDePasse) throws Exception {
		return (MockHttpSession) mvc.perform(post("/api/auth/connexion").with(csrf())
				.param("email", email).param("motDePasse", motDePasse))
				.andExpect(status().isOk()).andReturn().getRequest().getSession(false);
	}

	private MockHttpSession admin() throws Exception {
		return connecter("admin@test.tn", "MotDePasse-Test");
	}

	@Test
	void visiteurDoitSeConnecter() throws Exception {
		mvc.perform(get("/api/etudiants")).andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").exists());
		mvc.perform(get("/api/auth/moi")).andExpect(status().isNoContent());
		for (String page : new String[] { "/", "/etudiant/index", "/espace-etudiant", "/stage/index" }) {
			mvc.perform(get(page)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
		}
		mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("connexion"))
				.andExpect(content().string(containsString("name=\"_csrf\"")));
	}

	@Test
	void connexionAccepteSeulementLeBonMotDePasse() throws Exception {
		mvc.perform(post("/api/auth/connexion").with(csrf()).param("email", "amira@t.tn")
				.param("motDePasse", "mauvais")).andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect."));
		mvc.perform(get("/api/auth/moi").session(connecter("amira@t.tn", MDP)))
				.andExpect(jsonPath("$.role").value("ETUDIANT"))
				.andExpect(jsonPath("$.id").value(amira.getId()))
				.andExpect(content().string(not(containsString("$2a$"))));
		assertNotEquals(MDP, amira.getMotDePasseHache());
	}

	@Test
	void chaqueRoleArriveDansSonEspace() throws Exception {
		mvc.perform(post("/login").with(csrf()).param("email", "amira@t.tn").param("motDePasse", MDP))
				.andExpect(redirectedUrl("/"));
		mvc.perform(post("/login").with(csrf()).param("email", "amira@t.tn").param("motDePasse", "non"))
				.andExpect(redirectedUrl("/login?error"));
		mvc.perform(get("/").session(connecter("amira@t.tn", MDP))).andExpect(redirectedUrl("/espace-etudiant"));
		mvc.perform(get("/").session(connecter("nadia@t.tn", MDP))).andExpect(redirectedUrl("/espace-enseignant"));
		mvc.perform(get("/").session(admin())).andExpect(view().name("index"))
				.andExpect(content().string(containsString("Se déconnecter")));
	}

	@Test
	void etudiantNeVoitQueSonDossier() throws Exception {
		MockHttpSession s = connecter("sami@t.tn", MDP);
		Long id = stageAmira.getId();
		for (String url : new String[] { "/api/etudiants", "/api/enseignants", "/api/statistiques",
				"/api/etudiants/" + amira.getId(), "/api/stages/recherche", "/api/stages/propositions",
				"/api/stages/" + id, "/api/stages/" + id + "/etapes", "/api/stages/" + id + "/declarations",
				"/api/stages/" + id + "/livrables", "/api/stages/" + id + "/reunions",
				"/api/stages/" + id + "/observations", "/api/stages/etudiant/" + amira.getId() + "/historique",
				"/api/stages/etudiant/" + amira.getId() + "/actif", "/api/stages/enseignant/" + nadia.getId() }) {
			mvc.perform(get(url).session(s)).andExpect(status().isForbidden());
		}
		for (String page : new String[] { "/etudiant/index", "/stage/index", "/statistiques", "/espace-enseignant" }) {
			mvc.perform(get(page).session(s)).andExpect(status().isForbidden())
					.andExpect(forwardedUrl("/acces-refuse"));
		}
		mvc.perform(get("/api/etudiants/" + sami.getId()).session(s)).andExpect(status().isOk());
		mvc.perform(get("/api/entreprises").session(s)).andExpect(status().isOk());
		mvc.perform(get("/api/stages/" + id).session(connecter("amira@t.tn", MDP))).andExpect(status().isOk());
	}

	@Test
	void lIdentiteEnvoyeeDansLaRequeteEstIgnoree() throws Exception {
		MockHttpSession s = connecter("sami@t.tn", MDP);
		mvc.perform(delete("/api/stages/" + stageAmira.getId() + "/proposition").session(s).with(csrf())
				.param("etudiantId", amira.getId().toString())).andExpect(status().isForbidden());
		mvc.perform(post("/api/stages").session(s).with(csrf()).param("etudiantId", amira.getId().toString())
				.param("entrepriseId", entreprise.getId().toString())
				.contentType(MediaType.APPLICATION_JSON).content(STAGE_JSON))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.etudiantId").value(sami.getId()));
		// Le formulaire Thymeleaf ne peut pas écraser le stage d'un autre.
		mvc.perform(post("/espace-etudiant/stage/save").session(s).with(csrf())
				.param("id", stageAmira.getId().toString()).param("idEntreprise", entreprise.getId().toString())
				.param("sujet", "Sujet détourné").param("dateDebut", "2027-02-01").param("dateFin", "2027-06-01"));
		assertEquals("Sujet d'Amira", stages.consulterStage(stageAmira.getId()).getSujet());
	}

	@Test
	void encadrantNAgitQueSurSesStages() throws Exception {
		Long etape = stages.consulterStage(stageAmira.getId()).getEtapes().get(0).getId();
		MockHttpSession autre = connecter("karim@t.tn", MDP);
		mvc.perform(get("/api/stages/" + stageAmira.getId()).session(autre)).andExpect(status().isForbidden());
		mvc.perform(put("/api/etapes/" + etape + "/validation").session(autre).with(csrf())
				.param("enseignantId", nadia.getId().toString())
				.contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
		mvc.perform(get("/api/stages/enseignant/" + nadia.getId()).session(autre)).andExpect(status().isForbidden());
		mvc.perform(get("/api/entreprises").session(autre)).andExpect(status().isForbidden());

		MockHttpSession encadrante = connecter("nadia@t.tn", MDP);
		mvc.perform(get("/api/stages/" + stageAmira.getId()).session(encadrante)).andExpect(status().isOk());
		mvc.perform(get("/espace-enseignant/stage/" + stageAmira.getId()).session(encadrante))
				.andExpect(status().isOk());
		mvc.perform(put("/api/stages/" + stageAmira.getId() + "/encadrant").session(encadrante).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("{\"enseignantId\":" + karim.getId() + "}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void administrateurAttribueLesMotsDePasse() throws Exception {
		MockHttpSession a = admin();
		String fiche = """
				{"nom":"Neuf","prenom":"Ali","email":"ali@t.tn","matricule":"E9"%s}""";
		mvc.perform(post("/api/etudiants").session(a).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(fiche.formatted(""))).andExpect(status().isConflict());
		mvc.perform(post("/api/etudiants").session(a).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(fiche.formatted(",\"motDePasse\":\"court\""))).andExpect(status().isConflict());
		mvc.perform(post("/api/etudiants").session(a).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(fiche.formatted(",\"motDePasse\":\"premier-mdp\""))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.accesActif").value(true));
		connecter("ali@t.tn", "premier-mdp");

		// Nouveau mot de passe : l'ancien ne vaut plus et la session ouverte est fermée.
		MockHttpSession session = connecter("sami@t.tn", MDP);
		mvc.perform(post("/etudiant/update").session(a).with(csrf()).param("id", sami.getId().toString())
				.param("nom", "Ben Ali").param("prenom", "Sami").param("email", "sami@t.tn")
				.param("matricule", "E2").param("motDePasse", "nouveau-mdp")).andExpect(status().isOk());
		mvc.perform(get("/api/entreprises").session(session)).andExpect(status().isUnauthorized());
		connecter("sami@t.tn", "nouveau-mdp");
		mvc.perform(post("/api/auth/connexion").with(csrf()).param("email", "sami@t.tn")
				.param("motDePasse", MDP)).andExpect(status().isUnauthorized());
	}

	@Test
	void modifierSansMotDePasseConserveLAcces() throws Exception {
		mvc.perform(put("/api/enseignants/" + nadia.getId()).session(admin()).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"Khelifi\",\"prenom\":\"Nadia\",\"email\":\"nadia@t.tn\",\"grade\":\"Professeur\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.grade").value("Professeur"));
		connecter("nadia@t.tn", MDP);
	}

	@Test
	void compteSansMotDePasseNePeutPasSeConnecter() throws Exception {
		sami.setMotDePasseHache(null);
		assertNull(sami.getMotDePasseHache());
		mvc.perform(post("/api/auth/connexion").with(csrf()).param("email", "sami@t.tn").param("motDePasse", ""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void ecritureSansJetonCsrfEstRefusee() throws Exception {
		MockHttpSession a = admin();
		mvc.perform(delete("/api/etudiants/" + sami.getId()).session(a)).andExpect(status().isForbidden());
		mvc.perform(post("/etudiant/delete").session(a).param("id", sami.getId().toString()))
				.andExpect(status().isForbidden());
		mvc.perform(get("/etudiant/delete").session(a).param("id", sami.getId().toString()))
				.andExpect(status().isMethodNotAllowed());
	}

	@Test
	void erreurDUnePageResteUnePage() throws Exception {
		mvc.perform(get("/stage/details").param("id", "999999").session(admin()))
				.andExpect(view().name("error-metier"))
				.andExpect(content().string(containsString("Ressource introuvable")));
	}
}
