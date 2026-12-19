package com.devtec.stages.service;

import com.devtec.stages.dto.AuthDtos.AuthResponse;
import com.devtec.stages.dto.AuthDtos.LoginRequest;
import com.devtec.stages.dto.AuthDtos.MessageResponse;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.entity.Compte;
import com.devtec.stages.exception.AuthentificationException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CompteRepository;
import com.devtec.stages.security.JwtService;
import com.devtec.stages.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentification : vérifie login + mot de passe (comparaison BCrypt) et délivre un jeton JWT.
 * AUCUN identifiant n'est codé en dur : tout est lu dans la table compte.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /** Message volontairement identique pour « login inconnu » et « mauvais mot de passe » (sécurité). */
    public static final String MSG_IDENTIFIANTS_INCORRECTS = "Identifiant ou mot de passe incorrect.";
    public static final String MSG_COMPTE_DESACTIVE = "Ce compte est désactivé. Contactez l'administrateur.";
    public static final String MSG_MDP_OUBLIE =
            "Si un compte correspond à cet identifiant, un e-mail de réinitialisation vient d'être envoyé.";

    private final CompteRepository compteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EntityMapper mapper;
    private final MailService mailService;

    public AuthService(CompteRepository compteRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       EntityMapper mapper, MailService mailService) {
        this.compteRepository = compteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
        this.mailService = mailService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        if (req == null || req.login() == null || req.mdp() == null) {
            throw new AuthentificationException(MSG_IDENTIFIANTS_INCORRECTS);
        }
        Compte compte = compteRepository.findByLogin(req.login().trim())
                .orElseThrow(() -> new AuthentificationException(MSG_IDENTIFIANTS_INCORRECTS));
        if (!passwordEncoder.matches(req.mdp(), compte.getMdp())) {
            throw new AuthentificationException(MSG_IDENTIFIANTS_INCORRECTS);
        }
        if (!compte.isActif()) {
            throw new AuthentificationException(MSG_COMPTE_DESACTIVE);
        }
        log.info("Connexion réussie : {} ({})", compte.getLogin(), compte.getRole());
        return new AuthResponse(jwtService.genererToken(compte), compte.getRole(), compte.getLogin(),
                mapper.toUtilisateurDto(compte.getUtilisateur()));
    }

    /**
     * Mot de passe oublié : réponse TOUJOURS identique (on ne révèle pas si le compte existe).
     * Si le compte existe, un e-mail (simulé) invite à contacter l'administrateur.
     */
    @Transactional(readOnly = true)
    public MessageResponse motDePasseOublie(String loginOuEmail) {
        compteRepository.findByLogin(loginOuEmail.trim()).ifPresent(c ->
                mailService.envoyer(c.getUtilisateur().getEmail(), "DevTec — Réinitialisation du mot de passe",
                        "Une demande de réinitialisation a été faite pour le compte " + c.getLogin()
                                + ". L'administrateur vous communiquera un mot de passe temporaire."));
        return new MessageResponse(MSG_MDP_OUBLIE);
    }

    /** Informations de l'utilisateur connecté (GET /api/auth/me). */
    @Transactional(readOnly = true)
    public UtilisateurDto moi() {
        Long compteId = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() -> new AuthentificationException("Non connecté.")).compteId();
        return compteRepository.findById(compteId).map(c -> mapper.toUtilisateurDto(c.getUtilisateur()))
                .orElseThrow(() -> new AuthentificationException("Compte introuvable."));
    }
}
