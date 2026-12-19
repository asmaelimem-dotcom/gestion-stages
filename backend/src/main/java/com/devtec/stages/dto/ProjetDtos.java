package com.devtec.stages.dto;

import com.devtec.stages.dto.ReferentielDtos.CompetenceDto;
import com.devtec.stages.dto.ReferentielDtos.NiveauEtudesDto;
import com.devtec.stages.entity.enums.Niveau;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/** DTO des projets de stage et des tâches (front : ProjetStage, ProjetInput, Tache). */
public final class ProjetDtos {

    private ProjetDtos() { }

    /** Compétence requise + poids (classe d'association CompetenceProjet). */
    public record CompetenceRequiseDto(CompetenceDto competence, int poids) { }

    public record TacheDto(Long id, String libelle, boolean terminee, Long projetId) { }

    /** Projet complet renvoyé au front. duree est l'attribut dérivé (en mois). */
    public record ProjetDto(
            Long id,
            String titre,
            String description,
            LocalDate dateDebut,
            LocalDate dateFin,
            int duree,
            List<String> objectifs,
            List<NiveauEtudesDto> niveauxEtudes,
            List<CompetenceRequiseDto> competencesRequises,
            UtilisateurDto mentor,
            List<TacheDto> taches,
            boolean publie,
            LocalDate dateLimite) { }

    public record CompetenceRequiseInput(
            @NotNull(message = "La compétence est obligatoire.") Long competenceId,
            @Min(value = 1, message = "Le poids doit être compris entre 1 et 5.")
            @Max(value = 5, message = "Le poids doit être compris entre 1 et 5.") int poids) { }

    /**
     * Création / modification d'un projet.
     * Le champ duree envoyé par le front est accepté mais IGNORÉ : la durée est dérivée des dates.
     */
    public record ProjetInput(
            @NotBlank(message = "Le titre est obligatoire.")
            @Size(min = 5, max = 200, message = "Le titre doit contenir entre 5 et 200 caractères.")
            String titre,
            @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères.")
            String description,
            @NotNull(message = "La date de début est obligatoire.") LocalDate dateDebut,
            @NotNull(message = "La date de fin est obligatoire.") LocalDate dateFin,
            Integer duree,
            List<String> objectifs,
            @NotEmpty(message = "Choisissez au moins un niveau d'études.") List<Niveau> niveaux,
            @NotEmpty(message = "Ajoutez au moins une compétence requise.") List<@Valid CompetenceRequiseInput> competencesRequises,
            Long mentorId) { }

    /** Corps de PATCH /api/projets/{id}/publication. */
    public record PublicationInput(boolean publie, LocalDate dateLimite) { }

    /** Corps de PATCH /api/projets/{id}/mentor (mentorId null = désaffecter). */
    public record AffectationMentorInput(Long mentorId) { }

    public record TacheInput(
            @NotBlank(message = "Le libellé est obligatoire.")
            @Size(min = 3, max = 255, message = "Le libellé doit contenir entre 3 et 255 caractères.")
            String libelle) { }

    /** Modification partielle d'une tâche : seuls les champs non nuls sont appliqués. */
    public record TachePatch(
            @Size(min = 3, max = 255, message = "Le libellé doit contenir entre 3 et 255 caractères.") String libelle,
            Boolean terminee) { }
}
