package com.devtec.stages.controller;

import com.devtec.stages.dto.PersonneDtos.PersonneInput;
import com.devtec.stages.dto.ProjetDtos.ProjetDto;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.service.PersonneService;
import com.devtec.stages.service.ProjetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Informations personnelles gérées par le RH : mentors, stagiaires, agents RH.
 * Écrans front : /rh/personnes (rh.personnes.tsx), /rh/projets (liste des mentors).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Mentors, stagiaires et agents RH")
public class PersonneController {

    private final PersonneService personneService;
    private final ProjetService projetService;

    public PersonneController(PersonneService personneService, ProjetService projetService) {
        this.personneService = personneService;
        this.projetService = projetService;
    }

    // ---------------------------------------------------------------- mentors
    @GetMapping("/mentors")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN')")
    public List<UtilisateurDto> mentors() {
        return personneService.listerMentors();
    }

    @PostMapping("/mentors")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto creerMentor(@Valid @RequestBody PersonneInput in) {
        return personneService.creerMentor(in);
    }

    @PutMapping("/mentors/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto modifierMentor(@PathVariable Long id, @Valid @RequestBody PersonneInput in) {
        return personneService.modifierMentor(id, in);
    }

    @DeleteMapping("/mentors/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public void supprimerMentor(@PathVariable Long id) {
        personneService.supprimerMentor(id);
    }

    /** Projets d'un mentor (le mentor connecté ne peut voir que les siens). Écran : /mentor. */
    @GetMapping("/mentors/{id}/projets")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN','MENTOR')")
    public List<ProjetDto> projetsDuMentor(@PathVariable Long id) {
        return projetService.projetsDuMentor(id);
    }

    // ---------------------------------------------------------------- stagiaires
    @GetMapping("/stagiaires")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN')")
    public List<UtilisateurDto> stagiaires() {
        return personneService.listerStagiaires();
    }

    @PostMapping("/stagiaires")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto creerStagiaire(@Valid @RequestBody PersonneInput in) {
        return personneService.creerStagiaire(in);
    }

    @PutMapping("/stagiaires/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto modifierStagiaire(@PathVariable Long id, @Valid @RequestBody PersonneInput in) {
        return personneService.modifierStagiaire(id, in);
    }

    @DeleteMapping("/stagiaires/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public void supprimerStagiaire(@PathVariable Long id) {
        personneService.supprimerStagiaire(id);
    }

    // ---------------------------------------------------------------- agents RH
    @GetMapping("/agents-rh")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMIN')")
    public List<UtilisateurDto> agents() {
        return personneService.listerAgentsRH();
    }

    @PostMapping("/agents-rh")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto creerAgent(@Valid @RequestBody PersonneInput in) {
        return personneService.creerAgentRH(in);
    }

    @PutMapping("/agents-rh/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public UtilisateurDto modifierAgent(@PathVariable Long id, @Valid @RequestBody PersonneInput in) {
        return personneService.modifierAgentRH(id, in);
    }

    @DeleteMapping("/agents-rh/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public void supprimerAgent(@PathVariable Long id) {
        personneService.supprimerAgentRH(id);
    }
}
