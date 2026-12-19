package com.devtec.stages.security;

import com.devtec.stages.dto.ApiErreur;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Réponses JSON (au lieu des pages HTML par défaut) quand Spring Security bloque une requête :
 *  - 401 : pas de jeton ou jeton invalide/expiré ;
 *  - 403 : jeton valide mais rôle insuffisant.
 */
@Component
public class RestSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public RestSecurityHandlers(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        ecrire(res, req, HttpServletResponse.SC_UNAUTHORIZED, "Non authentifié",
                "Authentification requise : votre session a expiré ou vous n'êtes pas connecté.");
    }

    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex) throws IOException {
        ecrire(res, req, HttpServletResponse.SC_FORBIDDEN, "Accès refusé",
                "Accès refusé : votre rôle ne permet pas cette action.");
    }

    private void ecrire(HttpServletResponse res, HttpServletRequest req, int status, String erreur, String message)
            throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiErreur body = new ApiErreur(LocalDateTime.now(), status, erreur, message, req.getRequestURI(), null);
        objectMapper.writeValue(res.getOutputStream(), body);
    }
}
