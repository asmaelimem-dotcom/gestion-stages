package com.devtec.stages.exception;

/** Levée quand une ressource demandée n'existe pas → HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }

    /** Fabrique pratique : RessourceIntrouvableException.de("Projet", 12) → "Projet introuvable (id = 12)." */
    public static RessourceIntrouvableException de(String ressource, Object id) {
        return new RessourceIntrouvableException(ressource + " introuvable (id = " + id + ").");
    }
}
