package com.devtec.stages.security;

import com.devtec.stages.entity.Compte;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

/**
 * Création et vérification des jetons JWT (JSON Web Token), signés en HMAC-SHA256.
 *
 * Contenu du jeton : sub = login, role = rôle, uid = id de l'utilisateur, exp = expiration.
 * La clé secrète vient de la configuration (variable d'environnement JWT_SECRET en production).
 */
@Service
public class JwtService {

    private final SecretKey cle;
    private final long dureeValiditeMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:480}") long expirationMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret doit contenir au moins 32 caractères (256 bits).");
        }
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeValiditeMs = expirationMinutes * 60_000L;
    }

    /** Génère un jeton pour un compte authentifié. */
    public String genererToken(Compte compte) {
        Date maintenant = new Date();
        return Jwts.builder()
                .subject(compte.getLogin())
                .claim("role", compte.getRole().name())
                .claim("uid", compte.getUtilisateur().getId())
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + dureeValiditeMs))
                .signWith(cle)
                .compact();
    }

    /**
     * Vérifie la signature et l'expiration puis renvoie le login (sujet du jeton).
     * Renvoie Optional.empty() si le jeton est invalide, falsifié ou expiré.
     */
    public Optional<String> extraireLogin(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
