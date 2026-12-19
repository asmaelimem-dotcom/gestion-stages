package com.devtec.stages.exception;

import com.devtec.stages.dto.ApiErreur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion CENTRALISÉE des erreurs : chaque exception est transformée en réponse JSON
 * {@link ApiErreur} avec un message en français et le bon code HTTP.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Erreurs de validation des DTO (@Valid) → 400 avec le détail champ par champ. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErreur> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            details.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        String premier = details.isEmpty() ? "Données invalides." : details.values().iterator().next();
        return construire(HttpStatus.BAD_REQUEST, "Requête invalide", premier, req, details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErreur> contrainte(ConstraintViolationException ex, HttpServletRequest req) {
        String msg = ex.getConstraintViolations().stream().findFirst()
                .map(v -> v.getMessage()).orElse("Données invalides.");
        return construire(HttpStatus.BAD_REQUEST, "Requête invalide", msg, req, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErreur> jsonIllisible(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return construire(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Le corps de la requête est illisible ou contient une valeur non reconnue.", req, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErreur> typeParametre(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return construire(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Paramètre « " + ex.getName() + " » invalide.", req, null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ApiErreur> regleMetier(RegleMetierException ex, HttpServletRequest req) {
        HttpStatus st = ex.isConflit() ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
        return construire(st, ex.isConflit() ? "Conflit" : "Règle de gestion non respectée", ex.getMessage(), req, null);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ApiErreur> introuvable(RessourceIntrouvableException ex, HttpServletRequest req) {
        return construire(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage(), req, null);
    }

    @ExceptionHandler(AuthentificationException.class)
    public ResponseEntity<ApiErreur> authentification(AuthentificationException ex, HttpServletRequest req) {
        return construire(HttpStatus.UNAUTHORIZED, "Non authentifié", ex.getMessage(), req, null);
    }

    /** Refus d'accès levé par @PreAuthorize ou par nos contrôles de propriété → 403. */
    @ExceptionHandler({AccessDeniedException.class, AccesRefuseException.class})
    public ResponseEntity<ApiErreur> accesRefuse(RuntimeException ex, HttpServletRequest req) {
        String msg = ex instanceof AccesRefuseException ? ex.getMessage()
                : "Accès refusé : votre rôle ne permet pas cette action.";
        return construire(HttpStatus.FORBIDDEN, "Accès refusé", msg, req, null);
    }

    /** Violation d'une contrainte de la base (UNIQUE, FK…) non anticipée par le service → 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErreur> integrite(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violation d'intégrité : {}", ex.getMostSpecificCause().getMessage());
        return construire(HttpStatus.CONFLICT, "Conflit",
                "Opération impossible : elle viole une contrainte de la base (doublon ou donnée encore utilisée).", req, null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErreur> methode(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return construire(HttpStatus.METHOD_NOT_ALLOWED, "Méthode non autorisée",
                "La méthode " + ex.getMethod() + " n'est pas supportée pour cette adresse.", req, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErreur> pasDeRoute(NoResourceFoundException ex, HttpServletRequest req) {
        return construire(HttpStatus.NOT_FOUND, "Ressource introuvable", "Adresse inconnue : " + req.getRequestURI(), req, null);
    }

    /** Filet de sécurité : toute autre erreur → 500 (le détail technique reste dans les logs). */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErreur> autre(Exception ex, HttpServletRequest req) {
        log.error("Erreur inattendue sur {}", req.getRequestURI(), ex);
        return construire(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne",
                "Une erreur inattendue est survenue. Réessayez plus tard.", req, null);
    }

    private ResponseEntity<ApiErreur> construire(HttpStatus st, String erreur, String message,
                                                 HttpServletRequest req, Map<String, String> details) {
        ApiErreur body = new ApiErreur(LocalDateTime.now(), st.value(), erreur, message, req.getRequestURI(), details);
        return ResponseEntity.status(st).body(body);
    }
}
