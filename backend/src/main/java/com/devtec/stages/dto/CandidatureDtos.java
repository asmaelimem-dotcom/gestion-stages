package com.devtec.stages.dto;

import com.devtec.stages.dto.ProjetDtos.ProjetDto;
import com.devtec.stages.dto.ReferentielDtos.CompetenceDto;
import com.devtec.stages.dto.ReferentielDtos.NiveauEtudesDto;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.StatutCandidature;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/** DTO des candidatures et des conventions (front : Candidature, CandidatureInput, ConventionStage). */
public final class CandidatureDtos {

    private CandidatureDtos() { }

    /** Candidature renvoyée au front ; score = attribut dérivé /score calculé par le service. */
    public record CandidatureDto(
            Long id,
            String nomCandidate,
            String prenom,
            String adresse,
            String email,
            String telephone,
            LocalDate dateCandidature,
            StatutCandidature statut,
            int score,
            NiveauEtudesDto niveauEtudes,
            List<CompetenceDto> competences,
            String cvNom,
            ProjetDto projet) { }

    /** Dépôt d'une candidature (public, sans compte). */
    public record CandidatureInput(
            @NotBlank(message = "Le nom est obligatoire.") @Size(min = 2, max = 80, message = "Le nom doit contenir entre 2 et 80 caractères.") String nomCandidate,
            @NotBlank(message = "Le prénom est obligatoire.") @Size(min = 2, max = 80, message = "Le prénom doit contenir entre 2 et 80 caractères.") String prenom,
            @NotBlank(message = "L'adresse est obligatoire.") @Size(max = 255) String adresse,
            @NotBlank(message = "L'e-mail est obligatoire.") @Email(message = "Adresse e-mail invalide.") String email,
            @NotBlank(message = "Le téléphone est obligatoire.")
            @Pattern(regexp = "^\\+?[\\d\\s]{8,15}$", message = "Numéro invalide (8 à 15 chiffres).") String telephone,
            @NotNull(message = "Choisissez votre niveau d'études.") Niveau niveau,
            @NotEmpty(message = "Sélectionnez au moins une compétence.") List<Long> competenceIds,
            @Size(max = 255) String cvNom,
            @NotNull(message = "Le projet est obligatoire.") Long projetId) { }

    /** Corps de PATCH /api/candidatures/{id}/statut. */
    public record StatutInput(@NotNull(message = "Le statut est obligatoire.") StatutCandidature statut) { }

    /** Convention renvoyée au front : projet et mentor sont déduits de la candidature. */
    public record ConventionDto(
            Long id,
            String numero,
            LocalDate dateCreation,
            CandidatureDto candidature,
            ProjetDto projet,
            UtilisateurDto mentor) { }

    /** Corps de POST /api/conventions. */
    public record ConventionInput(@NotNull(message = "La candidature est obligatoire.") Long candidatureId) { }

    /** Réponse de GET /api/stagiaire/mon-stage (écran « Mon stage » du stagiaire). */
    public record MonStageDto(
            UtilisateurDto stagiaire,
            CandidatureDto candidature,
            ProjetDto projet,
            UtilisateurDto mentor,
            ConventionDto convention,
            int progression) { }
}
