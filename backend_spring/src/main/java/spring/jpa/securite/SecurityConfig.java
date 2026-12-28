package spring.jpa.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
import spring.jpa.repository.PersonneRepository;

/**
 * Configuration de sécurité des pages Thymeleaf (SSR) :
 * authentification par formulaire et contrôle d'accès par rôle.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN = Role.ADMIN.name();
    private static final String ENSEIGNANT = Role.ENSEIGNANT.name();
    private static final String ETUDIANT = Role.ETUDIANT.name();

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
    SecurityFilterChain pages(HttpSecurity http, SessionRegistry sessions) throws Exception {
        return http
                .authorizeHttpRequests(requetes -> requetes
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**", "/error", "/favicon.ico", "/favicon.svg").permitAll()
                        .requestMatchers("/espace-etudiant/**").hasRole(ETUDIANT)
                        .requestMatchers("/espace-enseignant/**").hasRole(ENSEIGNANT)
                        .requestMatchers("/").authenticated()
                        .anyRequest().hasRole(ADMIN))
                .formLogin(connexion -> connexion.loginPage("/login")
                        .usernameParameter("email").passwordParameter("motDePasse")
                        .defaultSuccessUrl("/", true))
                .logout(sortie -> sortie.logoutUrl("/logout").logoutSuccessUrl("/login?sortie"))
                .exceptionHandling(erreurs -> erreurs.accessDeniedPage("/acces-refuse"))
                .sessionManagement(session -> session.maximumSessions(-1).sessionRegistry(sessions)
                        .expiredUrl("/login?expire"))
                .build();
    }
}
