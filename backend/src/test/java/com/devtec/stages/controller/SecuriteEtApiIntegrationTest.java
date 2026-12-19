package com.devtec.stages.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'INTÉGRATION de bout en bout : application Spring complète + base H2 chargée avec les
 * données de démonstration (DataInitializer, profil "test") + requêtes HTTP simulées (MockMvc).
 *
 * On vérifie notamment la sécurité par rôle : 200 (autorisé), 401 (non connecté), 403 (rôle insuffisant).
 * @Transactional : chaque test est annulé à la fin → les tests restent indépendants.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("API REST — sécurité par rôle et scénarios métier")
class SecuriteEtApiIntegrationTest {

    /** Horloge figée au 01/12/2026 : les tests ne dépendent pas de la date réelle d'exécution. */
    @TestConfiguration
    static class HorlogeDeTest {
        @Bean
        @Primary
        Clock horlogeFixe() {
            return Clock.fixed(LocalDate.of(2026, 12, 1).atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        }
    }

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    /** Se connecte avec un compte de démonstration et renvoie l'en-tête "Bearer <jeton>". */
    private String bearer(String login, String mdp) throws Exception {
        String rep = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"mdp\":\"" + mdp + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(rep).get("token").asText();
    }

    // ------------------------------------------------------------------ authentification

    @Test
    @DisplayName("CT-57 : POST /api/auth/login correct → 200, jeton et rôle RESPONSABLE_RH")
    void loginCorrect() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"rh@devtec.com\",\"mdp\":\"Rh@12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.role").value("RESPONSABLE_RH"))
                .andExpect(jsonPath("$.utilisateur.prenom").value("Hela"));
    }

    @Test
    @DisplayName("CT-58 : POST /api/auth/login incorrect → 401 avec message en français")
    void loginIncorrect() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"rh@devtec.com\",\"mdp\":\"faux\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Identifiant ou mot de passe incorrect."));
    }

    @Test
    @DisplayName("CT-59 : compte désactivé (ines.trabelsi) → 401")
    void compteDesactive() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"ines.trabelsi@devtec.com\",\"mdp\":\"Mentor@123\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------ 200 / 401 / 403

    @Test
    @DisplayName("CT-60 : GET /api/comptes sans jeton → 401")
    void comptesSansJeton() throws Exception {
        mvc.perform(get("/api/comptes")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CT-61 : GET /api/comptes avec un jeton RH → 403")
    void comptesAvecRh() throws Exception {
        mvc.perform(get("/api/comptes").header("Authorization", bearer("rh@devtec.com", "Rh@12345")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CT-62 : GET /api/comptes avec un jeton ADMIN → 200 et 6 comptes")
    void comptesAvecAdmin() throws Exception {
        mvc.perform(get("/api/comptes").header("Authorization", bearer("admin@devtec.com", "Admin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    @DisplayName("CT-63 : jeton falsifié → 401")
    void jetonFalsifie() throws Exception {
        mvc.perform(get("/api/candidatures").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CT-64 : catalogue public sans jeton → 200, seulement les projets publiés")
    void cataloguePublic() throws Exception {
        mvc.perform(get("/api/projets/catalogue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].titre", hasItem("Développement d'une application mobile")));
    }

    // ------------------------------------------------------------------ scénarios métier

    @Test
    @DisplayName("CT-65 : RH — candidatures du projet 1 triées : Mehdi (100) puis Amira (80) puis Sarra")
    void candidaturesTriees() throws Exception {
        mvc.perform(get("/api/candidatures").param("projetId", "1")
                        .header("Authorization", bearer("rh@devtec.com", "Rh@12345")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].prenom").value("Mehdi"))
                .andExpect(jsonPath("$[0].score").value(100))
                .andExpect(jsonPath("$[1].prenom").value("Amira"))
                .andExpect(jsonPath("$[1].score").value(80))
                .andExpect(jsonPath("$[2].prenom").value("Sarra"));
    }

    @Test
    @DisplayName("CT-66 : candidature publique après la date limite (projet 5) → 400")
    void candidatureHorsDelai() throws Exception {
        String corps = """
                {"nomCandidate":"Test","prenom":"Yassine","adresse":"Sfax","email":"yassine@mail.com",
                 "telephone":"+216 55 111 222","niveau":"LICENCE","competenceIds":[13],"cvNom":"cv.pdf","projetId":5}""";
        mvc.perform(post("/api/candidatures").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La date limite de candidature est dépassée."));
    }

    @Test
    @DisplayName("CT-67 : candidature publique valide (projet 1, avant le 15/01/2027) → 201, score calculé")
    void candidatureValide() throws Exception {
        String corps = """
                {"nomCandidate":"Test","prenom":"Yassine","adresse":"Sfax","email":"yassine@mail.com",
                 "telephone":"+216 55 111 222","niveau":"MASTERE","competenceIds":[1,2],"cvNom":"cv.pdf","projetId":1}""";
        mvc.perform(post("/api/candidatures").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.score").value(67)); // (5+5)/15 × 100 = 66,7 → 67
    }

    @Test
    @DisplayName("CT-68 : e-mail invalide → 400 avec message de validation")
    void validationEmail() throws Exception {
        String corps = """
                {"nomCandidate":"Test","prenom":"Yassine","adresse":"Sfax","email":"pas-un-email",
                 "telephone":"+216 55 111 222","niveau":"MASTERE","competenceIds":[1],"cvNom":"cv.pdf","projetId":1}""";
        mvc.perform(post("/api/candidatures").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.email").value("Adresse e-mail invalide."));
    }

    @Test
    @DisplayName("CT-69 : RH génère la convention de Mehdi (stage de février 2027) → \"01-1-2027\"")
    void genererConvention() throws Exception {
        mvc.perform(post("/api/conventions").contentType(MediaType.APPLICATION_JSON).content("{\"candidatureId\":2}")
                        .header("Authorization", bearer("rh@devtec.com", "Rh@12345")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("01-1-2027"))
                .andExpect(jsonPath("$.mentor.nom").value("Ben Salah"));
    }

    @Test
    @DisplayName("CT-70 : le mentor ne peut pas générer de convention → 403")
    void mentorNePeutPasGenerer() throws Exception {
        mvc.perform(post("/api/conventions").contentType(MediaType.APPLICATION_JSON).content("{\"candidatureId\":2}")
                        .header("Authorization", bearer("mentor@devtec.com", "Mentor@123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CT-71 : stagiaire — mon stage : projet mobile, convention 01-6-2026, progression 50 %")
    void monStage() throws Exception {
        String rep = mvc.perform(get("/api/stagiaire/mon-stage")
                        .header("Authorization", bearer("stagiaire@devtec.com", "Stagiaire@123")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode n = json.readTree(rep);
        assertEquals("Développement d'une application mobile", n.get("projet").get("titre").asText());
        assertEquals("01-6-2026", n.get("convention").get("numero").asText());
        assertEquals(50, n.get("progression").asInt());
        assertEquals(10, n.get("projet").get("taches").size());
    }

    @Test
    @DisplayName("CT-72 : un mentor ne peut pas modifier la tâche du projet d'un autre mentor → 403")
    void mentorProjetDUnAutre() throws Exception {
        // Le projet 2 appartient à Ines Trabelsi, pas à Karim (mentor@devtec.com)
        mvc.perform(patch("/api/projets/2/taches/6").contentType(MediaType.APPLICATION_JSON).content("{\"terminee\":true}")
                        .header("Authorization", bearer("mentor@devtec.com", "Mentor@123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CT-73 : création d'un projet avec dateFin < dateDebut → 400")
    void projetDatesInvalides() throws Exception {
        String corps = """
                {"titre":"Projet incohérent","dateDebut":"2027-06-30","dateFin":"2027-02-01","objectifs":["A"],
                 "niveaux":["LICENCE"],"competencesRequises":[{"competenceId":1,"poids":3}]}""";
        mvc.perform(post("/api/projets").contentType(MediaType.APPLICATION_JSON).content(corps)
                        .header("Authorization", bearer("rh@devtec.com", "Rh@12345")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La date de fin doit être postérieure à la date de début."));
    }
}
