package spring.jpa.api;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import spring.jpa.api.dto.ApiDtos.ErrorDto;
import spring.jpa.exception.AccesRefuseException;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;

@RestControllerAdvice(basePackages = "spring.jpa.api")
public class ApiExceptionHandler {
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErrorDto> introuvable(
            RessourceIntrouvableException exception, HttpServletRequest request) {
        return erreur(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErrorDto> accesRefuse(
            AccesRefuseException exception, HttpServletRequest request) {
        return erreur(HttpStatus.FORBIDDEN, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErrorDto> regleMetier(
            RegleMetierException exception, HttpServletRequest request) {
        return erreur(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> argumentsInvalides(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return erreur(HttpStatus.BAD_REQUEST, "La requête contient des champs invalides.",
                request, fields);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDto> contraintesInvalides(
            ConstraintViolationException exception, HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                fields.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        return erreur(HttpStatus.BAD_REQUEST, "Un paramètre de la requête est invalide.",
                request, fields);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ErrorDto> formatInvalide(Exception exception, HttpServletRequest request) {
        return erreur(HttpStatus.BAD_REQUEST, "Le format ou la valeur d'un paramètre est invalide.",
                request, Map.of());
    }

    private ResponseEntity<ErrorDto> erreur(HttpStatus status, String message,
                                             HttpServletRequest request,
                                             Map<String, String> fields) {
        ErrorDto body = new ErrorDto(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, request.getRequestURI(), fields);
        return ResponseEntity.status(status).body(body);
    }
}
