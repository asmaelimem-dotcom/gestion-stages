package com.devtec.stages;

import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.StatutCandidature;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Fabrique de DONNÉES DE TEST réutilisées par les tests unitaires (aucune base de données).
 * Les identifiants sont fixés à la main pour que les comparaisons soient prévisibles.
 */
public final class DonneesDeTest {

    private DonneesDeTest() { }

    public static final Competence JAVA = competence(1L, "Java");
    public static final Competence REACT = competence(2L, "React");
    public static final Competence SQL = competence(3L, "SQL");
    public static final Competence PYTHON = competence(4L, "Python");

    public static Competence competence(Long id, String libelle) {
        Competence c = new Competence(libelle);
        c.setId(id);
        return c;
    }

    public static NiveauEtudes niveau(Niveau n) {
        NiveauEtudes ne = new NiveauEtudes(n);
        ne.setId((long) n.ordinal() + 1);
        return ne;
    }

    /**
     * Projet de référence : Java (poids 5), React (poids 3), SQL (poids 2) → total des poids = 10.
     * Niveau souhaité : MASTERE uniquement.
     */
    public static ProjetStage projetReference() {
        ProjetStage p = new ProjetStage("Projet de test", "Description", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30));
        p.setId(100L);
        p.setNiveauxEtudes(new HashSet<>(java.util.List.of(niveau(Niveau.MASTERE))));
        p.ajouterCompetence(JAVA, 5);
        p.ajouterCompetence(REACT, 3);
        p.ajouterCompetence(SQL, 2);
        p.setPublie(true);
        p.setDateLimite(LocalDate.of(2026, 5, 15));
        return p;
    }

    public static Candidature candidature(Long id, String prenom, Niveau niveau, ProjetStage projet,
                                          LocalDate date, Competence... competences) {
        Candidature c = new Candidature();
        c.setId(id);
        c.setPrenom(prenom);
        c.setNomCandidate("Test");
        c.setEmail(prenom.toLowerCase() + "@mail.com");
        c.setNiveauEtudes(niveau(niveau));
        c.setProjet(projet);
        c.setDateCandidature(date);
        c.setStatut(StatutCandidature.EN_ATTENTE);
        c.setCompetences(new ArrayList<>(Arrays.asList(competences)));
        return c;
    }
}
