package com.devtec.stages.controller;

import com.devtec.stages.dto.ReferentielDtos.*;
import com.devtec.stages.service.ReferentielService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Compétences et niveaux d'études. Lecture publique (catalogue, formulaire de candidature),
 * écriture réservée au RH. Écrans : /candidat, /mentor, /rh/competences.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Compétences et niveaux d'études")
public class ReferentielController {

    private final ReferentielService service;

    public ReferentielController(ReferentielService service) {
        this.service = service;
    }

    @GetMapping("/competences")
    public List<CompetenceDto> competences() {
        return service.listerCompetences();
    }

    @PostMapping("/competences")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CompetenceDto creerCompetence(@Valid @RequestBody CompetenceInput in) {
        return service.creerCompetence(in);
    }

    @PutMapping("/competences/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CompetenceDto modifierCompetence(@PathVariable Long id, @Valid @RequestBody CompetenceInput in) {
        return service.modifierCompetence(id, in);
    }

    @DeleteMapping("/competences/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public void supprimerCompetence(@PathVariable Long id) {
        service.supprimerCompetence(id);
    }

    @GetMapping("/niveaux")
    public List<NiveauEtudesDto> niveaux() {
        return service.listerNiveaux();
    }

    @PostMapping("/niveaux")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public NiveauEtudesDto creerNiveau(@Valid @RequestBody NiveauInput in) {
        return service.creerNiveau(in.niveau());
    }

    @DeleteMapping("/niveaux/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public void supprimerNiveau(@PathVariable Long id) {
        service.supprimerNiveau(id);
    }
}
