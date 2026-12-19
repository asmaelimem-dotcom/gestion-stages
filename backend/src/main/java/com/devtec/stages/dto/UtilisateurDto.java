package com.devtec.stages.dto;

import com.devtec.stages.entity.enums.Niveau;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Informations personnelles d'un utilisateur (front : Utilisateur / Mentor / Stagiaire / AgentRH).
 * - specialite n'est renseignée que pour un mentor ;
 * - niveauEtudes n'est renseigné que pour un stagiaire.
 * Les champs null ne sont pas envoyés dans le JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UtilisateurDto(
        Long id,
        String nom,
        String prenom,
        String adresse,
        String email,
        String telephone,
        String specialite,
        Niveau niveauEtudes) { }
