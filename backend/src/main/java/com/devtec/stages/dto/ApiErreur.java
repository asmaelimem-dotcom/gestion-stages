package com.devtec.stages.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Format UNIQUE des erreurs renvoyées par l'API (construit par GlobalExceptionHandler).
 * Le front affiche le champ "message" (en français).
 * Exemple : {"status":400,"erreur":"Requête invalide","message":"Adresse e-mail invalide.", ...}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErreur(
        LocalDateTime timestamp,
        int status,
        String erreur,
        String message,
        String chemin,
        Map<String, String> details) { }
