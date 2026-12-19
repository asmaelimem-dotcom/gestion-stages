package com.devtec.stages.security;

import com.devtec.stages.repository.CompteRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtre exécuté une fois par requête :
 *  1. lit l'en-tête "Authorization: Bearer &lt;jeton&gt;" ;
 *  2. vérifie le jeton (signature + expiration) ;
 *  3. recharge le compte en base (pour tenir compte d'une désactivation ou d'un changement de rôle) ;
 *  4. place l'utilisateur connecté et son rôle ("ROLE_MENTOR"…) dans le contexte de sécurité.
 * Sans jeton valide, la requête continue « anonyme » : les URL protégées répondront 401.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CompteRepository compteRepository;

    public JwtAuthenticationFilter(JwtService jwtService, CompteRepository compteRepository) {
        this.jwtService = jwtService;
        this.compteRepository = compteRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String entete = request.getHeader("Authorization");
        if (entete != null && entete.startsWith("Bearer ")) {
            String token = entete.substring(7);
            jwtService.extraireLogin(token)
                    .flatMap(compteRepository::findByLogin)
                    .filter(compte -> compte.isActif())
                    .ifPresent(compte -> {
                        UtilisateurConnecte principal = new UtilisateurConnecte(
                                compte.getId(), compte.getLogin(), compte.getRole(), compte.getUtilisateur().getId());
                        var auth = new UsernamePasswordAuthenticationToken(principal, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + compte.getRole().name())));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
        }
        chain.doFilter(request, response);
    }
}
