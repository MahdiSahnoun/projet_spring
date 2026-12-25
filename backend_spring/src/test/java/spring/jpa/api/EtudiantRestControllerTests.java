package spring.jpa.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import Interfaces.ICompteService;
import Interfaces.IEtudiantService;
import spring.jpa.model.Etudiant;

class EtudiantRestControllerTests {
    private ICompteService comptes;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        comptes = mock(ICompteService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new EtudiantRestController(mock(IEtudiantService.class), comptes))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void creationRetourneUnDtoEtUnEmplacement() throws Exception {
        Etudiant saved = new Etudiant("Ben Ali", "Sami", "sami@example.com", "ET-2026", "3GL");
        saved.setId(17L);
        when(comptes.creerEtudiant(any(Etudiant.class), eq("motdepasse1"))).thenReturn(saved);

        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Ben Ali",
                                  "prenom": "Sami",
                                  "email": "sami@example.com",
                                  "matricule": "ET-2026",
                                  "niveau": "3GL",
                                  "motDePasse": "motdepasse1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(17))
                .andExpect(jsonPath("$.nomComplet").value("Sami Ben Ali"))
                .andExpect(jsonPath("$.matricule").value("ET-2026"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist())
                .andExpect(jsonPath("$.motDePasseHache").doesNotExist())
                .andExpect(jsonPath("$.stages").doesNotExist());
    }

    @Test
    void corpsInvalideRetourne400AvecLesErreursDeChamps() throws Exception {
        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "",
                                  "prenom": "",
                                  "email": "email-invalide",
                                  "matricule": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nom").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }
}
