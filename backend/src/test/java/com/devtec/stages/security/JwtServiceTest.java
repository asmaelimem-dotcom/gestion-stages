package com.devtec.stages.security;

import com.devtec.stages.entity.AgentRH;
import com.devtec.stages.entity.Compte;
import com.devtec.stages.entity.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires du jeton JWT (aucun contexte Spring). */
@DisplayName("JwtService — jetons JWT")
class JwtServiceTest {

    private static final String SECRET = "cle-de-test-suffisamment-longue-pour-hs256-0123456789";
    private JwtService jwtService;
    private Compte compte;

    @BeforeEach
    void preparer() {
        jwtService = new JwtService(SECRET, 60);
        AgentRH rh = new AgentRH("Mejri", "Hela", "Sfax", "rh@devtec.com", "+216 70 000 002");
        rh.setId(2L);
        compte = new Compte("rh@devtec.com", "$2a$10$hash", Role.RESPONSABLE_RH, rh);
    }

    @Test
    @DisplayName("CT-47 : un jeton généré redonne le login de son propriétaire")
    void allerRetour() {
        String token = jwtService.genererToken(compte);
        assertNotNull(token);
        assertEquals("rh@devtec.com", jwtService.extraireLogin(token).orElseThrow());
    }

    @Test
    @DisplayName("CT-48 : jeton falsifié, signé avec une autre clé ou vide → rejeté")
    void jetonInvalide() {
        String token = jwtService.genererToken(compte);
        assertTrue(jwtService.extraireLogin(token + "x").isEmpty());
        JwtService autre = new JwtService("une-autre-cle-secrete-tres-longue-pour-le-test-987654", 60);
        assertTrue(autre.extraireLogin(token).isEmpty());
        assertTrue(jwtService.extraireLogin("").isEmpty());
    }

    @Test
    @DisplayName("CT-49 : clé secrète trop courte → refus au démarrage")
    void cleTropCourte() {
        assertThrows(IllegalStateException.class, () -> new JwtService("courte", 60));
    }
}
