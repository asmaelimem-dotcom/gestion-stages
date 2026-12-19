package com.devtec.stages.controller;

import com.devtec.stages.dto.CandidatureDtos.CandidatureDto;
import com.devtec.stages.dto.ProjetDtos.*;
import com.devtec.stages.service.CandidatureService;
import com.devtec.stages.service.ProjetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Projets de stage et tâches.
 * Écrans : /candidat (catalogue), /candidat/projets/$id, /rh/projets, /mentor, /mentor/projets/$id.
 */
@RestController
@RequestMapping("/api/projets")
@Tag(name = "Projets de stage et tâches")
public class ProjetController {

    private final ProjetService projetService;
    private final CandidatureService candidatureService;

    public ProjetController(ProjetService projetService, CandidatureService candidatureService) {
        this.projetService = projetService;
        this.candidatureService = candidatureService;
    }

    @Operation(summary = "RH/Admin : tous les projets ; Mentor : ses projets")
    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN','MENTOR')")
    public List<ProjetDto> lister() {
        return projetService.lister();
    }

    @Operation(summary = "Catalogue public des projets publiés")
    @GetMapping("/catalogue")
    public List<ProjetDto> catalogue() {
        return projetService.catalogue();
    }

    @Operation(summary = "Détail d'un projet (public s'il est publié)")
    @GetMapping("/{id}")
    public ProjetDto detail(@PathVariable Long id) {
        return projetService.detail(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public ProjetDto creer(@Valid @RequestBody ProjetInput in) {
        return projetService.creer(in);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public ProjetDto modifier(@PathVariable Long id, @Valid @RequestBody ProjetInput in) {
        return projetService.modifier(id, in);
    }

    @Operation(summary = "Supprimer un projet (ses tâches sont supprimées avec lui)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public void supprimer(@PathVariable Long id) {
        projetService.supprimer(id);
    }

    @Operation(summary = "RH : publier au catalogue et fixer la date limite des candidatures")
    @PatchMapping("/{id}/publication")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ProjetDto publier(@PathVariable Long id, @RequestBody PublicationInput in) {
        return projetService.publier(id, in);
    }

    @Operation(summary = "RH : affecter un mentor au projet")
    @PatchMapping("/{id}/mentor")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ProjetDto affecterMentor(@PathVariable Long id, @RequestBody AffectationMentorInput in) {
        return projetService.affecterMentor(id, in.mentorId());
    }

    @Operation(summary = "RH : candidatures du projet triées automatiquement (niveau puis score)")
    @GetMapping("/{id}/candidatures/tri")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public List<CandidatureDto> candidaturesTriees(@PathVariable Long id) {
        return candidatureService.trierPourProjet(id);
    }

    // ---------------------------------------------------------------- tâches (composition)
    @GetMapping("/{id}/taches")
    @PreAuthorize("isAuthenticated()")
    public List<TacheDto> taches(@PathVariable Long id) {
        return projetService.listerTaches(id);
    }

    @PostMapping("/{id}/taches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public TacheDto ajouterTache(@PathVariable Long id, @Valid @RequestBody TacheInput in) {
        return projetService.ajouterTache(id, in);
    }

    @PatchMapping("/{id}/taches/{tacheId}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public TacheDto modifierTache(@PathVariable Long id, @PathVariable Long tacheId, @Valid @RequestBody TachePatch patch) {
        return projetService.modifierTache(id, tacheId, patch);
    }

    @DeleteMapping("/{id}/taches/{tacheId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','MENTOR')")
    public void supprimerTache(@PathVariable Long id, @PathVariable Long tacheId) {
        projetService.supprimerTache(id, tacheId);
    }
}
