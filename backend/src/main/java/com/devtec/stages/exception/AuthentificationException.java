package com.devtec.stages.exception;

/** Identifiants incorrects ou compte désactivé → HTTP 401. */
public class AuthentificationException extends RuntimeException {

    public AuthentificationException(String message) {
        super(message);
    }
}
