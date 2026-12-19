package com.devtec.stages.security;

import com.devtec.stages.entity.enums.Role;

/**
 * « Principal » placé dans le contexte de sécurité après validation du jeton JWT.
 * Il permet aux services de savoir QUI fait la requête (ex. quel mentor modifie un projet).
 *
 * @param compteId      id du compte
 * @param login         login du compte
 * @param role          rôle attribué par l'administrateur
 * @param utilisateurId id de l'utilisateur propriétaire (Mentor, AgentRH, Stagiaire…)
 */
public record UtilisateurConnecte(Long compteId, String login, Role role, Long utilisateurId) {

    public boolean aLeRole(Role r) {
        return role == r;
    }
}
