package com.devtec.stages.repository;

import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'INTÉGRATION de la couche persistance avec @DataJpaTest :
 * base H2 en mémoire, transaction annulée (rollback) après chaque test.
 */
@DataJpaTest
@DisplayName("Dépôts JPA — contraintes et composition")
class RepositoryJpaTest {

    @Autowired private TestEntityManager em;
    @Autowired private ProjetStageRepository projetRepository;
    @Autowired private TacheRepository tacheRepository;
    @Autowired private CompteRepository compteRepository;
    @Autowired private ConventionStageRepository conventionRepository;
    @Autowired private CandidatureRepository candidatureRepository;

    private Mentor mentor;
    private NiveauEtudes master;
    private Competence java;

    @BeforeEach
    void preparer() {
        mentor = em.persist(new Mentor("Ben Salah", "Karim", "Sfax", "k@devtec.com", "+216 22 100 200", "Back-end"));
        master = em.persist(new NiveauEtudes(Niveau.MASTERE));
        java = em.persist(new Competence("Java"));
    }

    private ProjetStage nouveauProjet(String titre) {
        ProjetStage p = new ProjetStage(titre, "desc", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30));
        p.setMentor(mentor);
        p.getNiveauxEtudes().add(master);
        p.ajouterCompetence(java, 5);
        p.ajouterTache(new Tache("Maquettes", true));
        p.ajouterTache(new Tache("Développement", false));
        return p;
    }

    @Test
    @DisplayName("CT-53 : composition — supprimer un projet supprime ses tâches")
    void compositionProjetTaches() {
        ProjetStage p = projetRepository.save(nouveauProjet("Application mobile"));
        em.flush();
        assertEquals(2, tacheRepository.count());

        projetRepository.delete(p);
        em.flush();

        assertEquals(0, tacheRepository.count());
        assertTrue(projetRepository.findById(p.getId()).isEmpty());
    }

    @Test
    @DisplayName("CT-54 : le login d'un compte est unique")
    void loginUnique() {
        AgentRH a = em.persist(new AgentRH("A", "A", "Sfax", "a@devtec.com", null));
        AgentRH b = em.persist(new AgentRH("B", "B", "Sfax", "b@devtec.com", null));
        compteRepository.saveAndFlush(new Compte("rh@devtec.com", "$2a$10$x", Role.RESPONSABLE_RH, a));
        assertThrows(DataIntegrityViolationException.class, () ->
                compteRepository.saveAndFlush(new Compte("rh@devtec.com", "$2a$10$y", Role.RESPONSABLE_RH, b)));
    }

    @Test
    @DisplayName("CT-55 : recherche des conventions d'une session par suffixe \"-6-2026\"")
    void conventionsParSession() {
        ProjetStage p = projetRepository.save(nouveauProjet("Projet conventions"));
        Candidature c1 = candidatureAcceptee(p, "a@mail.com");
        Candidature c2 = candidatureAcceptee(p, "b@mail.com");
        Candidature c3 = candidatureAcceptee(p, "c@mail.com");
        conventionRepository.save(new ConventionStage("01-6-2026", LocalDate.now(), c1));
        conventionRepository.save(new ConventionStage("02-6-2026", LocalDate.now(), c2));
        conventionRepository.save(new ConventionStage("01-1-2027", LocalDate.now(), c3));
        em.flush();

        List<ConventionStage> juin2026 = conventionRepository.findByNumeroEndingWith("-6-2026");
        assertEquals(2, juin2026.size());
    }

    @Test
    @DisplayName("CT-56 : une candidature n'a qu'une seule convention (candidature_id unique)")
    void uneConventionParCandidature() {
        ProjetStage p = projetRepository.save(nouveauProjet("Projet unique"));
        Candidature c = candidatureAcceptee(p, "x@mail.com");
        conventionRepository.saveAndFlush(new ConventionStage("01-6-2026", LocalDate.now(), c));
        assertThrows(DataIntegrityViolationException.class, () ->
                conventionRepository.saveAndFlush(new ConventionStage("02-6-2026", LocalDate.now(), c)));
    }

    private Candidature candidatureAcceptee(ProjetStage p, String email) {
        Candidature c = new Candidature();
        c.setNomCandidate("Nom");
        c.setPrenom("Prenom");
        c.setEmail(email);
        c.setDateCandidature(LocalDate.of(2026, 5, 1));
        c.setProjet(p);
        c.setNiveauEtudes(master);
        c.setCompetences(new java.util.ArrayList<>(List.of(java)));
        c.setStatut(com.devtec.stages.entity.enums.StatutCandidature.ACCEPTEE);
        return candidatureRepository.save(c);
    }
}
