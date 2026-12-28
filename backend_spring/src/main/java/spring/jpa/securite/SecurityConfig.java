package spring.jpa.securite;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import spring.jpa.api.dto.ApiDtos.CompteDto;
import spring.jpa.api.dto.ApiDtos.ErrorDto;
import spring.jpa.repository.PersonneRepository;
import tools.jackson.databind.json.JsonMapper;

/**
 * Deux chaînes de filtres partagent la même session : l'API répond en JSON
 * (401, 403), les pages Thymeleaf redirigent vers le formulaire de connexion.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN = Role.ADMIN.name();
    private static final String ENSEIGNANT = Role.ENSEIGNANT.name();
    private static final String ETUDIANT = Role.ETUDIANT.name();

    private final JsonMapper json;

    public SecurityConfig(JsonMapper json) {
        this.json = json;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService comptes(PersonneRepository personnes) {
        return email -> personnes.findByEmail(email.trim()).map(CompteConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }

    /** Recense les sessions, pour fermer celles d'un compte modifié ou supprimé. */
    @Bean
    SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    @Order(1)
    SecurityFilterChain api(HttpSecurity http, SessionRegistry sessions) throws Exception {
        return http.securityMatcher("/api/**")
                .authorizeHttpRequests(requetes -> requetes
                        .requestMatchers("/api/auth/**").permitAll()
                        // Actions de l'étudiant sur son propre stage
                        .requestMatchers(HttpMethod.POST, "/api/stages", "/api/stages/*/declarations",
                                "/api/stages/*/livrables").hasRole(ETUDIANT)
                        .requestMatchers(HttpMethod.PUT, "/api/stages/*", "/api/etapes/*/soumission")
                        .hasRole(ETUDIANT)
                        .requestMatchers(HttpMethod.DELETE, "/api/stages/*/proposition", "/api/livrables/*")
                        .hasRole(ETUDIANT)
                        // Actions de l'encadrant sur les stages qui lui sont affectés
                        .requestMatchers(HttpMethod.POST, "/api/stages/*/reunions", "/api/stages/*/observations")
                        .hasRole(ENSEIGNANT)
                        .requestMatchers(HttpMethod.PUT, "/api/stages/*/validation", "/api/etapes/*/validation",
                                "/api/etapes/*/revision", "/api/reunions/**").hasRole(ENSEIGNANT)
                        // Lectures partagées : le dossier demandé est contrôlé par @PreAuthorize
                        .requestMatchers(HttpMethod.GET, "/api/stages/propositions", "/api/stages/recherche")
                        .hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/stages/**", "/api/etudiants/*",
                                "/api/enseignants/*/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/entreprises/**").hasAnyRole(ADMIN, ETUDIANT)
                        .anyRequest().hasRole(ADMIN))
                .csrf(csrf -> csrf.spa())
                .formLogin(connexion -> connexion
                        .loginProcessingUrl("/api/auth/connexion")
                        .usernameParameter("email").passwordParameter("motDePasse")
                        .successHandler((requete, reponse, auth) -> ecrire(reponse, HttpStatus.OK,
                                CompteDto.de((CompteConnecte) auth.getPrincipal())))
                        .failureHandler((requete, reponse, ex) -> erreur(requete, reponse,
                                HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect.")))
                .logout(sortie -> sortie.logoutUrl("/api/auth/deconnexion")
                        .logoutSuccessHandler((requete, reponse, auth) ->
                                reponse.setStatus(HttpStatus.NO_CONTENT.value())))
                .exceptionHandling(erreurs -> erreurs
                        .authenticationEntryPoint((requete, reponse, ex) -> erreur(requete, reponse,
                                HttpStatus.UNAUTHORIZED, "Connectez-vous pour continuer."))
                        .accessDeniedHandler((requete, reponse, ex) -> erreur(requete, reponse,
                                HttpStatus.FORBIDDEN, "Votre rôle ne permet pas cette action.")))
                .sessionManagement(session -> session.maximumSessions(-1).sessionRegistry(sessions)
                        .expiredSessionStrategy(evenement -> erreur(evenement.getRequest(),
                                evenement.getResponse(), HttpStatus.UNAUTHORIZED,
                                "Votre compte a été modifié : reconnectez-vous.")))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain pages(HttpSecurity http, SessionRegistry sessions) throws Exception {
        return http
                .authorizeHttpRequests(requetes -> requetes
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**", "/error", "/favicon.ico").permitAll()
                        .requestMatchers("/espace-etudiant/**").hasRole(ETUDIANT)
                        .requestMatchers("/espace-enseignant/**").hasRole(ENSEIGNANT)
                        .requestMatchers("/").authenticated()
                        .anyRequest().hasRole(ADMIN))
                .formLogin(connexion -> connexion.loginPage("/login")
                        .usernameParameter("email").passwordParameter("motDePasse")
                        .defaultSuccessUrl("/", true))
                .logout(sortie -> sortie.logoutSuccessUrl("/login?sortie"))
                .exceptionHandling(erreurs -> erreurs.accessDeniedPage("/acces-refuse"))
                .sessionManagement(session -> session.maximumSessions(-1).sessionRegistry(sessions)
                        .expiredUrl("/login?expire"))
                .build();
    }

    private void erreur(HttpServletRequest requete, HttpServletResponse reponse,
                        HttpStatus statut, String message) throws IOException {
        ecrire(reponse, statut, new ErrorDto(LocalDateTime.now(), statut.value(),
                statut.getReasonPhrase(), message, requete.getRequestURI(), Map.of()));
    }

    private void ecrire(HttpServletResponse reponse, HttpStatus statut, Object corps) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding("UTF-8");
        json.writeValue(reponse.getWriter(), corps);
    }
}
