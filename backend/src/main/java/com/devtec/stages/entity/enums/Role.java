package com.devtec.stages.entity.enums;

/**
 * Rôles attribués par l'administrateur à chaque compte.
 * Spring Security les manipule sous la forme "ROLE_ADMIN", "ROLE_RESPONSABLE_RH", etc.
 */
public enum Role {
    ADMIN,
    RESPONSABLE_RH,
    MENTOR,
    STAGIAIRE
}
