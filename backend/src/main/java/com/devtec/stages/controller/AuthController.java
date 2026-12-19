package com.devtec.stages.controller;

import com.devtec.stages.dto.AuthDtos.*;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

// authentifiaction ecran front : LoginPage (src/components/app/LoginPage.tsx)
//@RestController:
//pour Spring que cette classe Controller REST
//recue les requêtes HTTP w retourne des réponses
//généralement sous forme JSON
@RestController
//Toutes les routes dans cette classe commance par /api/auth
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Connexion : renvoie un jeton JWT, le rôle et l'utilisateur")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @Operation(summary = "Mot de passe oublié (réponse générique)")
    @PostMapping("/forgot-password")
    public MessageResponse motDePasseOublie(@Valid @RequestBody ForgotPasswordRequest req) {
        return authService.motDePasseOublie(req.login());
    }

    @Operation(summary = "Utilisateur connecté")
    @GetMapping("/me")
    public UtilisateurDto moi() {
        return authService.moi();
    }
}
