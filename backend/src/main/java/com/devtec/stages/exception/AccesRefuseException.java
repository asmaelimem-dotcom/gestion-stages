package com.devtec.stages.exception;

/**
 * Accès refusé à une ressource précise (ex. un mentor qui tente de modifier le projet d'un
 * autre mentor) → HTTP 403. Complète les contrôles par rôle faits avec @PreAuthorize.
 */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
