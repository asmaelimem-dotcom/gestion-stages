package com.devtec.stages.security;

import com.devtec.stages.entity.enums.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/** Accès pratique à l'utilisateur connecté depuis les services. */
public final class SecurityUtils {

    private SecurityUtils() { }

    /** Utilisateur connecté, ou vide si la requête est anonyme (ex. candidat sans compte). */
    public static Optional<UtilisateurConnecte> utilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurConnecte u) {
            return Optional.of(u);
        }
        return Optional.empty();
    }

    public static boolean estConnecteAvecRole(Role role) {
        return utilisateurConnecte().map(u -> u.role() == role).orElse(false);
    }
}
