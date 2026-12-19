package com.devtec.stages.controller;

import com.devtec.stages.dto.PersonneDtos.*;
import com.devtec.stages.service.CompteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/comptes")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Comptes (administrateur)")
public class CompteController {

    private final CompteService compteService;

    public CompteController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping
    public List<CompteDto> lister() {
        return compteService.lister();
    }

    @Operation(summary = "Créer un compte et lui attribuer un rôle")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompteDto creer(@Valid @RequestBody CompteInput in) {
        return compteService.creer(in);
    }

    @PutMapping("/{id}")
    public CompteDto modifier(@PathVariable Long id, @Valid @RequestBody CompteInput in) {
        return compteService.modifier(id, in);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        compteService.supprimer(id);
    }

    @Operation(summary = "Activer / désactiver un compte")
    @PatchMapping("/{id}/actif")
    public CompteDto changerActif(@PathVariable Long id, @RequestBody ActifInput in) {
        return compteService.changerActif(id, in.actif());
    }

    @Operation(summary = "Réinitialiser le mot de passe (mot de passe temporaire renvoyé une fois)")
    @PostMapping("/{id}/reset-mdp")
    public ResetMdpResponse reinitialiser(@PathVariable Long id) {
        return compteService.reinitialiserMotDePasse(id);
    }
}
