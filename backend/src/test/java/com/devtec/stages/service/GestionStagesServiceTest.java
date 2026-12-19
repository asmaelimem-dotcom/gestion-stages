package com.devtec.stages.service;

import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ConventionStage;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.Tache;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.ConventionStageRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

import static com.devtec.stages.DonneesDeTest.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TESTS UNITAIRES du module « gérer stages » (question 5 du TP).
 *
 * Chaque test suit le processus vu en cours :
 *   1. CAS DE TEST      → @DisplayName (identifiant CT-xx repris dans docs/plan-de-tests.md)
 *   2. DONNÉES DE TEST  → section « Données »
 *   3. ORACLE           → résultat attendu, écrit AVANT l'exécution
 *   4. EXÉCUTION        → appel de la méthode testée
 *   5. COMPARAISON      → assertEquals / assertTrue / assertThrows…
 *   6. VERDICT          → JUnit affiche succès (vert) ou échec (rouge)
 *
 * Les dépôts (repositories) sont remplacés par des doublures Mockito : aucune base n'est utilisée.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GestionStagesService — méthodes métier du module « gérer stages »")
class GestionStagesServiceTest {

    /** Date « d'aujourd'hui » figée pour des tests reproductibles : 1er mai 2026. */
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 5, 1);
    private static Clock horlogeFixe;
    private static int nbTestsExecutes;

    @Mock
    private CandidatureRepository candidatureRepository;
    @Mock
    private ConventionStageRepository conventionRepository;

    private GestionStagesService service;
    private ProjetStage projet;

    @BeforeAll
    static void avantTousLesTests() {
        // Exécuté UNE fois avant tous les tests de la classe : préparation partagée.
        horlogeFixe = Clock.fixed(AUJOURDHUI.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        nbTestsExecutes = 0;
    }

    @BeforeEach
    void avantChaqueTest() {
        // Exécuté avant CHAQUE test : objets neufs => tests indépendants les uns des autres.
        service = new GestionStagesService(candidatureRepository, conventionRepository, horlogeFixe);
        projet = projetReference(); // Java(5), React(3), SQL(2) — niveau souhaité : MASTERE
    }

    @AfterEach
    void apresChaqueTest() {
        nbTestsExecutes++;
        projet = null;
    }

    @AfterAll
    static void apresTousLesTests() {
        System.out.println("[GestionStagesServiceTest] " + nbTestsExecutes + " tests exécutés.");
    }

    // =====================================================================================
    // calculerScore
    // =====================================================================================
    @Nested
    @DisplayName("calculerScore")
    class CalculScore {

        @Test
        @DisplayName("CT-01 : compétences partielles + niveau souhaité → 70")
        void scorePartielNiveauSouhaite() {
            // Données : candidat MASTERE possédant Java (5) et SQL (2) sur un total de 10
            Candidature c = candidature(1L, "Amira", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, SQL);
            // Oracle : 7 / 10 × 100 × 1 = 70
            int attendu = 70;
            // Exécution
            int obtenu = service.calculerScore(c);
            // Comparaison
            assertEquals(attendu, obtenu);
        }

        @Test
        @DisplayName("CT-02 : niveau non souhaité → pénalité de 20 % (56)")
        void scoreNiveauNonSouhaite() {
            Candidature c = candidature(1L, "Sarra", Niveau.LICENCE, projet, AUJOURDHUI, JAVA, SQL);
            // Oracle : 7 / 10 × 100 × 0,8 = 56
            assertEquals(56, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-03 : toutes les compétences + bon niveau → 100")
        void scoreMaximal() {
            Candidature c = candidature(1L, "Mehdi", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, REACT, SQL);
            assertEquals(100, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-04 : aucune compétence requise possédée → 0")
        void scoreNul() {
            Candidature c = candidature(1L, "Omar", Niveau.MASTERE, projet, AUJOURDHUI, PYTHON);
            assertEquals(0, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-05 : compétence en double → comptée une seule fois")
        void doublonsIgnores() {
            Candidature c = candidature(1L, "Lina", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, JAVA, JAVA);
            // Oracle : 5 / 10 × 100 = 50 (et non 150)
            assertEquals(50, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-06 : liste de compétences vide → 0")
        void listeVide() {
            Candidature c = candidature(1L, "Nour", Niveau.MASTERE, projet, AUJOURDHUI);
            assertEquals(0, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-07 : projet sans compétence requise → 0 (pas de division par zéro)")
        void projetSansCompetence() {
            ProjetStage vide = new ProjetStage("Vide", null, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 7, 1));
            Candidature c = candidature(1L, "Rami", Niveau.MASTERE, vide, AUJOURDHUI, JAVA);
            assertEquals(0, service.calculerScore(c));
        }

        @Test
        @DisplayName("CT-08 : candidature null → IllegalArgumentException")
        void candidatureNull() {
            assertThrows(IllegalArgumentException.class, () -> service.calculerScore((Candidature) null));
        }

        @Test
        @DisplayName("CT-09 : le score reste toujours entre 0 et 100")
        void bornesDuScore() {
            int score = service.calculerScore(candidature(1L, "X", Niveau.INGENIEUR, projet, AUJOURDHUI, JAVA, REACT));
            assertTrue(score >= 0 && score <= 100, "score hors bornes : " + score);
        }
    }

    // =====================================================================================
    // genererNumeroConvention
    // =====================================================================================
    @Nested
    @DisplayName("genererNumeroConvention")
    class NumeroConvention {

        @Test
        @DisplayName("CT-10 : 3e étudiant recruté en juin 2026 → \"03-6-2026\" (exemple de l'énoncé)")
        void troisiemeRecruteJuin2026() {
            // Données : deux conventions existent déjà dans la session juin 2026
            when(conventionRepository.findByNumeroEndingWith("-6-2026")).thenReturn(List.of(
                    new ConventionStage("01-6-2026", AUJOURDHUI, null),
                    new ConventionStage("02-6-2026", AUJOURDHUI, null)));
            // Oracle
            String attendu = "03-6-2026";
            // Exécution
            String obtenu = service.genererNumeroConvention(6, 2026);
            // Comparaison
            assertEquals(attendu, obtenu);
            verify(conventionRepository, times(1)).findByNumeroEndingWith("-6-2026");
        }

        @Test
        @DisplayName("CT-11 : première convention d'une session → \"01-1-2027\"")
        void premiereDeLaSession() {
            when(conventionRepository.findByNumeroEndingWith("-1-2027")).thenReturn(new ArrayList<>());
            assertEquals("01-1-2027", service.genererNumeroConvention(1, 2027));
        }

        @Test
        @DisplayName("CT-12 : les autres sessions ne sont pas comptées et les « trous » sont respectés")
        void sessionsIndependantes() {
            // 05-1-2026 appartient à la session de janvier : ignoré pour juin
            String n = GestionStagesService.prochainNumero(List.of("01-6-2026", "02-6-2026", "05-1-2026"), 6, 2026);
            assertEquals("03-6-2026", n);
            // Rang suivant le PLUS GRAND rang existant (même s'il manque le 02)
            assertEquals("04-6-2026", GestionStagesService.prochainNumero(List.of("01-6-2026", "03-6-2026"), 6, 2026));
        }

        @Test
        @DisplayName("CT-13 : mois différent de 1 et 6 → IllegalArgumentException")
        void moisInvalide() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> service.genererNumeroConvention(3, 2026));
            assertTrue(ex.getMessage().contains("1 (janvier) ou 6 (juin)"));
            verifyNoInteractions(conventionRepository);
        }

        @Test
        @DisplayName("CT-14 : liste d'existants null → premier numéro ; rang ≥ 100 conservé")
        void casLimitesNumero() {
            assertEquals("01-6-2026", GestionStagesService.prochainNumero(null, 6, 2026));
            assertEquals("100-6-2026", GestionStagesService.formaterNumero(100, 6, 2026));
        }

        @Test
        @DisplayName("CT-15 : session de recrutement selon le mois de début du stage")
        void sessionRecrutement() {
            assertEquals(1, GestionStagesService.sessionRecrutement(LocalDate.of(2027, 2, 1)));
            assertEquals(6, GestionStagesService.sessionRecrutement(LocalDate.of(2026, 6, 1)));
            assertEquals(6, GestionStagesService.sessionRecrutement(LocalDate.of(2026, 7, 1)));
        }
    }

    // =====================================================================================
    // verifierDelaiCandidature (aujourd'hui = 01/05/2026)
    // =====================================================================================
    @Nested
    @DisplayName("verifierDelaiCandidature")
    class DelaiCandidature {

        @Test
        @DisplayName("CT-16 : avant la date limite → candidature acceptée")
        void avantDateLimite() {
            assertTrue(service.verifierDelaiCandidature(LocalDate.of(2026, 5, 15)));
        }

        @Test
        @DisplayName("CT-17 : le jour même de la date limite → candidature acceptée")
        void leJourMeme() {
            assertTrue(service.verifierDelaiCandidature(AUJOURDHUI));
        }

        @Test
        @DisplayName("CT-18 : après la date limite → candidature refusée")
        void apresDateLimite() {
            assertFalse(service.verifierDelaiCandidature(LocalDate.of(2026, 4, 30)));
        }

        @Test
        @DisplayName("CT-19 : pas de date limite (null) → candidatures ouvertes")
        void sansDateLimite() {
            assertTrue(service.verifierDelaiCandidature(null));
        }
    }

    // =====================================================================================
    // trierCandidatures / filtrerParNiveau
    // =====================================================================================
    @Nested
    @DisplayName("trierCandidatures et filtrerParNiveau")
    class TriEtFiltre {

        @Test
        @DisplayName("CT-20 : niveau souhaité d'abord, puis score décroissant")
        void triNiveauPuisScore() {
            // Données
            Candidature licence100 = candidature(1L, "Licence", Niveau.LICENCE, projet, AUJOURDHUI, JAVA, REACT, SQL); // 80 (pénalisé)
            Candidature master70 = candidature(2L, "Master70", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, SQL);       // 70
            Candidature master100 = candidature(3L, "Master100", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, REACT, SQL); // 100
            List<Candidature> entree = List.of(licence100, master70, master100);
            // Oracle : Master100, Master70 (niveau souhaité), puis Licence (niveau non souhaité)
            // Exécution
            List<Candidature> triee = service.trierCandidatures(entree);
            // Comparaison
            assertEquals(3, triee.size());
            assertSame(master100, triee.get(0));
            assertSame(master70, triee.get(1));
            assertSame(licence100, triee.get(2));
            assertNotSame(entree, triee, "la méthode doit renvoyer une NOUVELLE liste");
        }

        @Test
        @DisplayName("CT-21 : à score égal, le premier arrivé passe devant")
        void egaliteDepartageeParDate() {
            Candidature tardive = candidature(1L, "Tard", Niveau.MASTERE, projet, LocalDate.of(2026, 4, 20), JAVA);
            Candidature precoce = candidature(2L, "Tot", Niveau.MASTERE, projet, LocalDate.of(2026, 4, 2), JAVA);
            List<Candidature> triee = service.trierCandidatures(List.of(tardive, precoce));
            assertSame(precoce, triee.get(0));
        }

        @Test
        @DisplayName("CT-22 : liste vide ou null → liste vide (jamais null)")
        void listeVideOuNull() {
            assertTrue(service.trierCandidatures(new ArrayList<>()).isEmpty());
            List<Candidature> resultat = service.trierCandidatures((List<Candidature>) null);
            assertNotNull(resultat);
            assertTrue(resultat.isEmpty());
        }

        @Test
        @DisplayName("CT-23 : tri d'un projet → lit les candidatures du projet en base (doublure Mockito)")
        void triDepuisLeDepot() {
            Candidature a = candidature(1L, "A", Niveau.MASTERE, projet, AUJOURDHUI, JAVA);
            Candidature b = candidature(2L, "B", Niveau.MASTERE, projet, AUJOURDHUI, JAVA, REACT);
            when(candidatureRepository.findByProjetId(100L)).thenReturn(List.of(a, b));
            List<Candidature> triee = service.trierCandidatures(projet);
            assertEquals(List.of(b, a), triee);
            verify(candidatureRepository).findByProjetId(100L);
        }

        @Test
        @DisplayName("CT-24 : filtre par niveau d'études")
        void filtreParNiveau() {
            Candidature l = candidature(1L, "L", Niveau.LICENCE, projet, AUJOURDHUI, JAVA);
            Candidature m = candidature(2L, "M", Niveau.MASTERE, projet, AUJOURDHUI, JAVA);
            Candidature i = candidature(3L, "I", Niveau.INGENIEUR, projet, AUJOURDHUI, JAVA);
            List<Candidature> toutes = List.of(l, m, i);

            assertEquals(List.of(m), GestionStagesService.filtrerParNiveau(toutes, Niveau.MASTERE));
            assertEquals(3, GestionStagesService.filtrerParNiveau(toutes, null).size()); // pas de filtre
            assertTrue(GestionStagesService.filtrerParNiveau(null, Niveau.LICENCE).isEmpty());
        }
    }

    // =====================================================================================
    // validerDatesProjet / calculerProgression / durée dérivée
    // =====================================================================================
    @Nested
    @DisplayName("Validation des dates du projet et suivi")
    class DatesEtSuivi {

        @Test
        @DisplayName("CT-25 : dateFin après dateDebut → aucune exception")
        void datesValides() {
            assertDoesNotThrow(() -> GestionStagesService.validerDatesProjet(
                    LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 30)));
        }

        @Test
        @DisplayName("CT-26 : dateFin avant dateDebut → RegleMetierException")
        void finAvantDebut() {
            RegleMetierException ex = assertThrows(RegleMetierException.class, () ->
                    GestionStagesService.validerDatesProjet(LocalDate.of(2026, 9, 30), LocalDate.of(2026, 6, 1)));
            assertEquals("La date de fin doit être postérieure à la date de début.", ex.getMessage());
        }

        @Test
        @DisplayName("CT-27 : dateFin = dateDebut ou date null → RegleMetierException")
        void datesEgalesOuNulles() {
            LocalDate d = LocalDate.of(2026, 6, 1);
            assertThrows(RegleMetierException.class, () -> GestionStagesService.validerDatesProjet(d, d));
            assertThrows(RegleMetierException.class, () -> GestionStagesService.validerDatesProjet(null, d));
        }

        @Test
        @DisplayName("CT-28 : durée dérivée — 01/06/2026 → 30/09/2026 = 4 mois")
        void dureeDerivee() {
            assertEquals(4, projet.getDuree());
        }

        @Test
        @DisplayName("CT-29 : progression = tâches terminées / tâches totales")
        void progression() {
            List<Tache> taches = List.of(new Tache("a", true), new Tache("b", false), new Tache("c", true), new Tache("d", true));
            assertEquals(75, GestionStagesService.calculerProgression(taches));
            assertEquals(0, GestionStagesService.calculerProgression(List.of()));
            assertEquals(0, GestionStagesService.calculerProgression(null));
        }
    }

    @Test
    @Disabled("Illustration de @Disabled : règle à venir (bonus pour les candidats déjà stagiaires chez DevTec)")
    @DisplayName("CT-30 : bonus d'ancienneté (non implémenté)")
    void bonusAnciennete() {
        fail("Fonctionnalité non implémentée");
    }
}
