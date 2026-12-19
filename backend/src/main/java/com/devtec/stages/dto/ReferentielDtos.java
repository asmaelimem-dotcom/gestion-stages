package com.devtec.stages.dto;

import com.devtec.stages.entity.enums.Niveau;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTO des référentiels : compétences et niveaux d'études. */
public final class ReferentielDtos {

    private ReferentielDtos() { }

    public record CompetenceDto(Long id, String libelle) { }

    public record CompetenceInput(
            @NotBlank(message = "Le libellé est obligatoire.")
            @Size(min = 2, max = 100, message = "Le libellé doit contenir entre 2 et 100 caractères.")
            String libelle) { }

    public record NiveauEtudesDto(Long id, Niveau niveau) { }

    public record NiveauInput(@NotNull(message = "Le niveau est obligatoire.") Niveau niveau) { }
}
