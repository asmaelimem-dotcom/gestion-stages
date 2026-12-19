package com.devtec.stages.controller;

import com.devtec.stages.dto.CandidatureDtos.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.service.CandidatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Candidatures. Écrans : /candidat/projets/$id (dépôt), /rh/candidatures (tri, décision),
 * /mentor/stagiaires, /stagiaire/candidatures.
 */
@RestController
@RequestMapping("/api/candidatures")
@Tag(name = "Candidatures")
public class CandidatureController {

    private final CandidatureService service;

    public CandidatureController(CandidatureService service) {
        this.service = service;
    }

    @Operation(summary = "Liste filtrée et triée automatiquement (niveau d'études adéquat, puis score)")
    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN','MENTOR')")
    public List<CandidatureDto> lister(@RequestParam(name = "projets", required = false) List<Long> projets,
                                       @RequestParam(name = "projetId", required = false) Long projetId,
                                       @RequestParam(name = "niveau", required = false) Niveau niveau,
                                       @RequestParam(name = "statut", required = false) StatutCandidature statut) {
        List<Long> ids = projets == null ? new ArrayList<>() : new ArrayList<>(projets);
        if (projetId != null) ids.add(projetId);
        if (projets != null && projets.isEmpty() && projetId == null) return List.of(); // "projets=" vide
        return service.lister(ids, niveau, statut);
    }

    @Operation(summary = "Candidatures de l'utilisateur connecté (rapprochées par e-mail)")
    @GetMapping("/moi")
    @PreAuthorize("isAuthenticated()")
    public List<CandidatureDto> mesCandidatures() {
        return service.mesCandidatures();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CandidatureDto detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @Operation(summary = "Dépôt public d'une candidature (refusé après la date limite)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureDto soumettre(@Valid @RequestBody CandidatureInput in) {
        return service.soumettre(in);
    }

    @Operation(summary = "RH : accepter / refuser (e-mail simulé envoyé au candidat)")
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CandidatureDto changerStatut(@PathVariable Long id, @Valid @RequestBody StatutInput in) {
        return service.changerStatut(id, in.statut());
    }

    @PostMapping("/{id}/accepter")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CandidatureDto accepter(@PathVariable Long id) {
        return service.accepterCandidature(id);
    }

    @PostMapping("/{id}/refuser")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public CandidatureDto refuser(@PathVariable Long id) {
        return service.refuserCandidature(id);
    }
}
