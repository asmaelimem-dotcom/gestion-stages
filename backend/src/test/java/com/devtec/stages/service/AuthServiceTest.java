package com.devtec.stages.service;

import com.devtec.stages.dto.AuthDtos.AuthResponse;
import com.devtec.stages.dto.AuthDtos.LoginRequest;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.entity.Compte;
import com.devtec.stages.entity.Mentor;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.exception.AuthentificationException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CompteRepository;
import com.devtec.stages.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de l'authentification (login correct / incorrect / compte désactivé).
 * Le vrai encodeur BCrypt est utilisé ; le dépôt et le service JWT sont des doublures Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService — authentification")
class AuthServiceTest {

    private static final PasswordEncoder ENCODEUR = new BCryptPasswordEncoder();

    @Mock private CompteRepository compteRepository;
    @Mock private JwtService jwtService;
    @Mock private EntityMapper mapper;
    @Mock private MailService mailService;

    private AuthService authService;
    private Compte compteMentor;

    @BeforeEach
    void preparer() {
        authService = new AuthService(compteRepository, ENCODEUR, jwtService, mapper, mailService);
        Mentor karim = new Mentor("Ben Salah", "Karim", "Sfax", "k.bensalah@devtec.com", "+216 22 100 200", "Back-end");
        karim.setId(4L);
        compteMentor = new Compte("mentor@devtec.com", ENCODEUR.encode("Mentor@123"), Role.MENTOR, karim);
    }

    @Test
    @DisplayName("CT-31 : login et mot de passe corrects → jeton + rôle MENTOR")
    void loginCorrect() {
        // Données
        when(compteRepository.findByLogin("mentor@devtec.com")).thenReturn(Optional.of(compteMentor));
        when(jwtService.genererToken(compteMentor)).thenReturn("jeton.jwt.test");
        when(mapper.toUtilisateurDto(any())).thenReturn(
                new UtilisateurDto(4L, "Ben Salah", "Karim", "Sfax", "k.bensalah@devtec.com", "+216 22 100 200", "Back-end", null));
        // Exécution
        AuthResponse rep = authService.login(new LoginRequest("mentor@devtec.com", "Mentor@123"));
        // Comparaison avec l'oracle
        assertNotNull(rep);
        assertEquals("jeton.jwt.test", rep.token());
        assertEquals(Role.MENTOR, rep.role());
        assertEquals(4L, rep.utilisateur().id());
    }

    @Test
    @DisplayName("CT-32 : mauvais mot de passe → AuthentificationException (401)")
    void motDePasseIncorrect() {
        when(compteRepository.findByLogin("mentor@devtec.com")).thenReturn(Optional.of(compteMentor));
        AuthentificationException ex = assertThrows(AuthentificationException.class,
                () -> authService.login(new LoginRequest("mentor@devtec.com", "mauvais")));
        assertEquals(AuthService.MSG_IDENTIFIANTS_INCORRECTS, ex.getMessage());
        verify(jwtService, never()).genererToken(any());
    }

    @Test
    @DisplayName("CT-33 : login inconnu → même message que mot de passe incorrect")
    void loginInconnu() {
        when(compteRepository.findByLogin("inconnu@devtec.com")).thenReturn(Optional.empty());
        AuthentificationException ex = assertThrows(AuthentificationException.class,
                () -> authService.login(new LoginRequest("inconnu@devtec.com", "Mentor@123")));
        assertEquals(AuthService.MSG_IDENTIFIANTS_INCORRECTS, ex.getMessage());
    }

    @Test
    @DisplayName("CT-34 : compte désactivé → connexion refusée")
    void compteDesactive() {
        compteMentor.setActif(false);
        when(compteRepository.findByLogin("mentor@devtec.com")).thenReturn(Optional.of(compteMentor));
        AuthentificationException ex = assertThrows(AuthentificationException.class,
                () -> authService.login(new LoginRequest("mentor@devtec.com", "Mentor@123")));
        assertEquals(AuthService.MSG_COMPTE_DESACTIVE, ex.getMessage());
    }

    @Test
    @DisplayName("CT-35 : le mot de passe est stocké haché (BCrypt), jamais en clair")
    void motDePasseHache() {
        assertNotEquals("Mentor@123", compteMentor.getMdp());
        assertTrue(compteMentor.getMdp().startsWith("$2a$"));
        assertTrue(ENCODEUR.matches("Mentor@123", compteMentor.getMdp()));
    }

    @Test
    @DisplayName("CT-36 : mot de passe oublié → réponse générique, même pour un login inconnu")
    void motDePasseOublieGenerique() {
        when(compteRepository.findByLogin(anyString())).thenReturn(Optional.empty());
        assertEquals(AuthService.MSG_MDP_OUBLIE, authService.motDePasseOublie("personne@devtec.com").message());
        verifyNoInteractions(mailService);
    }
}
