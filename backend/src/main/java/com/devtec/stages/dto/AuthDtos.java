package com.devtec.stages.dto;

import com.devtec.stages.entity.enums.Role;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO (Data Transfer Objects) de l'authentification.
 * Les noms de champs correspondent EXACTEMENT au front (src/types/index.ts : AuthResponse).
 */
public final class AuthDtos {

    private AuthDtos() { }

    /** Corps de POST /api/auth/login. */
    public record LoginRequest(
            @NotBlank(message = "L'identifiant est obligatoire.") String login,
            @NotBlank(message = "Le mot de passe est obligatoire.") String mdp) { }

    /** Réponse de connexion : jeton JWT + rôle + informations de l'utilisateur. */
    public record AuthResponse(String token, Role role, String login, UtilisateurDto utilisateur) { }

    /** Corps de POST /api/auth/forgot-password. */
    public record ForgotPasswordRequest(
            @NotBlank(message = "L'identifiant ou l'e-mail est obligatoire.") String login) { }

    /** Réponse générique (on ne révèle jamais si le compte existe). */
    public record MessageResponse(String message) { }
}
