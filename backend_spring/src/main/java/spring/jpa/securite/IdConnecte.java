package spring.jpa.securite;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

/**
 * Injecte l'identifiant de la personne connectée. Il vient de la session, jamais
 * de la requête : on ne peut donc pas agir au nom de quelqu'un d'autre.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "id", errorOnInvalidType = true)
public @interface IdConnecte {
}
