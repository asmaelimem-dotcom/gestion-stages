package com.devtec.stages.dto;

import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.Role;
import jakarta.validation.constraints.*;

/** DTO des comptes et des informations personnelles (écrans Admin et RH « Stagiaires & mentors »). */
public final class PersonneDtos {

    private PersonneDtos() { }

    /** Expression régulière du téléphone : 8 à 15 chiffres, espaces et "+" initial autorisés (vide accepté). */
    public static final String REGEX_TELEPHONE = "^$|^\\+?[\\d\\s]{8,20}$";

    /** Compte renvoyé au front (le mot de passe n'est jamais renvoyé). */
    public record CompteDto(Long id, String login, Role role, boolean actif, UtilisateurDto utilisateur) { }

    /** Création / modification d'un compte par l'administrateur (front : CompteInput). */
    public record CompteInput(
            @NotBlank(message = "Le login est obligatoire.")
            @Size(min = 3, max = 120, message = "Le login doit contenir entre 3 et 120 caractères.")
            @Pattern(regexp = "^[A-Za-z0-9._@-]+$", message = "Le login ne doit pas contenir d'espace.")
            String login,
            @Size(min = 6, max = 100, message = "Le mot de passe doit contenir au moins 6 caractères.")
            String mdp,
            @NotNull(message = "Le rôle est obligatoire.") Role role,
            @NotBlank(message = "Le nom est obligatoire.") @Size(max = 80) String nom,
            @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 80) String prenom,
            @NotBlank(message = "L'e-mail est obligatoire.") @Email(message = "Adresse e-mail invalide.") String email,
            @Pattern(regexp = REGEX_TELEPHONE, message = "Numéro de téléphone invalide.") String telephone,
            @Size(max = 255) String adresse,
            String specialite) { }

    /** Corps de PATCH /api/comptes/{id}/actif. */
    public record ActifInput(boolean actif) { }

    /** Réponse de POST /api/comptes/{id}/reset-mdp. */
    public record ResetMdpResponse(String motDePasseTemporaire) { }

    /** Création / modification d'une personne par le RH (mentor, stagiaire ou agent RH). */
    public record PersonneInput(
            @NotBlank(message = "Le nom est obligatoire.") @Size(max = 80) String nom,
            @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 80) String prenom,
            @NotBlank(message = "L'e-mail est obligatoire.") @Email(message = "Adresse e-mail invalide.") String email,
            @Pattern(regexp = REGEX_TELEPHONE, message = "Numéro de téléphone invalide.") String telephone,
            @Size(max = 255) String adresse,
            @Size(max = 120) String specialite,
            Niveau niveauEtudes) { }
}
