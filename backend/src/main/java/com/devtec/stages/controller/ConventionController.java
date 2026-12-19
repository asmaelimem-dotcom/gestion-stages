package com.devtec.stages.controller;

import com.devtec.stages.dto.CandidatureDtos.ConventionDto;
import com.devtec.stages.dto.CandidatureDtos.ConventionInput;
import com.devtec.stages.dto.CandidatureDtos.MonStageDto;
import com.devtec.stages.service.ConventionService;
import com.devtec.stages.service.DashboardService;
import com.devtec.stages.service.EspaceStagiaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Conventions de stage, espace stagiaire et tableau de bord.
 * Écrans : /rh/conventions, /rh/conventions/$numero, /stagiaire, /stagiaire/convention, /rh (tableau de bord).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Conventions, espace stagiaire, tableau de bord")
public class ConventionController {

    private final ConventionService conventionService;
    private final EspaceStagiaireService espaceStagiaireService;
    private final DashboardService dashboardService;

    public ConventionController(ConventionService conventionService, EspaceStagiaireService espaceStagiaireService,
                                DashboardService dashboardService) {
        this.conventionService = conventionService;
        this.espaceStagiaireService = espaceStagiaireService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/conventions")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN')")
    public List<ConventionDto> lister() {
        return conventionService.lister();
    }

    @Operation(summary = "Convention par numéro (RH, mentor du projet ou stagiaire concerné)")
    @GetMapping("/conventions/{numero}")
    @PreAuthorize("isAuthenticated()")
    public ConventionDto parNumero(@PathVariable String numero) {
        return conventionService.parNumero(numero);
    }

    @Operation(summary = "RH : générer la convention d'une candidature acceptée (numéro NN-M-AAAA)")
    @PostMapping("/conventions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ConventionDto generer(@Valid @RequestBody ConventionInput in) {
        return conventionService.generer(in.candidatureId());
    }

    @Operation(summary = "Stagiaire : mon stage (projet, tâches, mentor, convention, avancement)")
    @GetMapping("/stagiaire/mon-stage")
    @PreAuthorize("hasRole('STAGIAIRE')")
    public MonStageDto monStage() {
        return espaceStagiaireService.monStage();
    }

    @Operation(summary = "Statistiques du tableau de bord selon le rôle connecté")
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> dashboard() {
        return dashboardService.statistiques();
    }
}
