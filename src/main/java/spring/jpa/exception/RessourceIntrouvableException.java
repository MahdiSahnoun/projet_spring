package spring.jpa.exception;
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String nom, Long id) { super(nom + " introuvable (id = " + id + ")"); }
}
