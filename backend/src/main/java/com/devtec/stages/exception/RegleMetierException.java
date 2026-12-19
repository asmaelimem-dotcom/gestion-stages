package com.devtec.stages.exception;

/**
 * Violation d'une règle de gestion (date de fin avant la date de début, date limite dépassée,
 * convention déjà générée…) → HTTP 400 par défaut, ou 409 (conflit) si conflit = true.
 */
public class RegleMetierException extends RuntimeException {

    private final boolean conflit;

    public RegleMetierException(String message) {
        this(message, false);
    }

    public RegleMetierException(String message, boolean conflit) {
        super(message);
        this.conflit = conflit;
    }

    /** Fabrique pour les conflits (doublon, ressource encore utilisée…) → HTTP 409. */
    public static RegleMetierException conflit(String message) {
        return new RegleMetierException(message, true);
    }

    public boolean isConflit() {
        return conflit;
    }
}
