
package com.devtec.stages.service;

import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.ConventionStageRepository;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GestionStagesService {

    public static final double COEF_NIVEAU_NON_SOUHAITE = 0.8;

    private final CandidatureRepository candidatureRepository;
    private final ConventionStageRepository conventionRepository;
    private final Clock clock;

    public GestionStagesService(
            CandidatureRepository candidatureRepository,
            ConventionStageRepository conventionRepository,
            Clock clock) {

        this.candidatureRepository = candidatureRepository;
        this.conventionRepository = conventionRepository;
        this.clock = clock;
    }

    // 1. Calculer le score d'une candidature
    public int calculerScore(Candidature candidature) {

        if (candidature == null || candidature.getProjet() == null) {
            throw new IllegalArgumentException(
                    "La candidature et son projet sont obligatoires pour calculer le score."
            );
        }

        Niveau niveau = candidature.getNiveauEtudes() == null
                ? null
                : candidature.getNiveauEtudes().getNiveau();

        return calculerScore(
                candidature.getProjet(),
                candidature.getCompetences(),
                niveau
        );
    }

    // 2. Calculer le score selon les compétences et le niveau
    public static int calculerScore(
            ProjetStage projet,
            Collection<Competence> competencesCandidat,
            Niveau niveau) {

        if (projet == null) {
            throw new IllegalArgumentException("Le projet est obligatoire.");
        }

        if (projet.getCompetencesRequises() == null
                || projet.getCompetencesRequises().isEmpty()) {
            return 0;
        }

        int totalPoids = projet.getCompetencesRequises()
                .stream()
                .filter(Objects::nonNull)
                .mapToInt(CompetenceProjet::getPoids)
                .sum();

        if (totalPoids <= 0) {
            return 0;
        }

        Set<String> possedees = new HashSet<>();

        if (competencesCandidat != null) {
            for (Competence competence : competencesCandidat) {
                if (competence != null) {
                    possedees.add(cle(competence));
                }
            }
        }

        int poidsObtenus = projet.getCompetencesRequises()
                .stream()
                .filter(Objects::nonNull)
                .filter(cp -> cp.getCompetence() != null)
                .filter(cp -> possedees.contains(cle(cp.getCompetence())))
                .mapToInt(CompetenceProjet::getPoids)
                .sum();

        double coef = niveauSouhaite(projet, niveau)
                ? 1.0
                : COEF_NIVEAU_NON_SOUHAITE;

        return (int) Math.round(
                poidsObtenus * 100.0 / totalPoids * coef
        );
    }

    // 3. Identifier une compétence
    private static String cle(Competence competence) {

        if (competence.getId() != null) {
            return "id:" + competence.getId();
        }

        String libelle = competence.getLibelle();

        return "lib:" + (
                libelle == null
                        ? ""
                        : libelle.trim().toLowerCase(Locale.ROOT)
        );
    }

    // 4. Vérifier si le niveau est souhaité
    public static boolean niveauSouhaite(
            ProjetStage projet,
            Niveau niveau) {

        return projet != null
                && niveau != null
                && projet.getNiveauxEtudes() != null
                && projet.getNiveauxEtudes()
                .stream()
                .filter(Objects::nonNull)
                .anyMatch(n -> n.getNiveau() == niveau);
    }

    // 5. Vérifier si le niveau du candidat est adéquat
    public static boolean estNiveauAdequat(Candidature candidature) {

        return candidature != null
                && candidature.getProjet() != null
                && candidature.getNiveauEtudes() != null
                && niveauSouhaite(
                        candidature.getProjet(),
                        candidature.getNiveauEtudes().getNiveau()
                );
    }

    // 6. Trier les candidatures d'un projet
    public List<Candidature> trierCandidatures(ProjetStage projet) {

        if (projet == null || projet.getId() == null) {
            return new ArrayList<>();
        }

        return trierCandidatures(
                candidatureRepository.findByProjetId(projet.getId())
        );
    }

    // 7. Trier une liste de candidatures
    public List<Candidature> trierCandidatures(
            List<Candidature> candidatures) {

        if (candidatures == null || candidatures.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Candidature, Integer> scores = new IdentityHashMap<>();

        for (Candidature candidature : candidatures) {
            if (candidature != null) {
                scores.put(candidature, calculerScore(candidature));
            }
        }

        List<Candidature> copie = candidatures.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));

        Comparator<Candidature> ordre = Comparator
                .comparing((Candidature c) ->
                        estNiveauAdequat(c) ? 0 : 1)
                .thenComparing((Candidature c) ->
                        -scores.getOrDefault(c, 0))
                .thenComparing((Candidature c) ->
                        c.getNiveauEtudes() == null
                                || c.getNiveauEtudes().getNiveau() == null
                                ? 0
                                : -c.getNiveauEtudes().getNiveau().ordinal())
                .thenComparing(
                        Candidature::getDateCandidature,
                        Comparator.nullsLast(Comparator.naturalOrder())
                );

        copie.sort(ordre);

        return copie;
    }

    // 8. Filtrer les candidatures par niveau
    public static List<Candidature> filtrerParNiveau(
            List<Candidature> candidatures,
            Niveau niveau) {

        if (candidatures == null) {
            return new ArrayList<>();
        }

        if (niveau == null) {
            return new ArrayList<>(candidatures);
        }

        return candidatures.stream()
                .filter(Objects::nonNull)
                .filter(c -> c.getNiveauEtudes() != null)
                .filter(c -> c.getNiveauEtudes().getNiveau() == niveau)
                .collect(Collectors.toList());
    }

    // 9. Générer un numéro de convention
    public String genererNumeroConvention(int mois, int annee) {

        verifierSession(mois, annee);

        List<String> existants = conventionRepository
                .findByNumeroEndingWith(suffixe(mois, annee))
                .stream()
                .filter(Objects::nonNull)
                .map(ConventionStage::getNumero)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return prochainNumero(existants, mois, annee);
    }

    // 10. Trouver le prochain numéro disponible
    public static String prochainNumero(
            Collection<String> numerosExistants,
            int mois,
            int annee) {

        verifierSession(mois, annee);

        String suffixe = suffixe(mois, annee);
        int max = 0;

        if (numerosExistants != null) {
            for (String numero : numerosExistants) {

                if (numero != null && numero.endsWith(suffixe)) {
                    try {
                        max = Math.max(
                                max,
                                Integer.parseInt(
                                        numero.substring(0, numero.indexOf('-'))
                                )
                        );
                    } catch (NumberFormatException ignored) {
                        // Numéro mal formé : ignoré
                    }
                }
            }
        }

        return formaterNumero(max + 1, mois, annee);
    }

    // 11. Formater le numéro de convention
    public static String formaterNumero(
            int rang,
            int mois,
            int annee) {

        if (rang < 1) {
            throw new IllegalArgumentException(
                    "Le rang doit être supérieur ou égal à 1."
            );
        }

        verifierSession(mois, annee);

        return String.format("%02d-%d-%d", rang, mois, annee);
    }

    // 12. Déterminer la session de recrutement
    public static int sessionRecrutement(LocalDate dateDebutStage) {

        if (dateDebutStage == null) {
            throw new IllegalArgumentException(
                    "La date de début du stage est obligatoire."
            );
        }

        return dateDebutStage.getMonthValue() < 6 ? 1 : 6;
    }

    private static String suffixe(int mois, int annee) {
        return "-" + mois + "-" + annee;
    }

    // 13. Vérifier la session
    private static void verifierSession(int mois, int annee) {

        if (mois != 1 && mois != 6) {
            throw new IllegalArgumentException(
                    "Le mois de recrutement doit être 1 (janvier) ou 6 (juin)."
            );
        }

        if (annee < 2000 || annee > 2100) {
            throw new IllegalArgumentException(
                    "Année de recrutement invalide : " + annee
            );
        }
    }

    // 14. Vérifier le délai de candidature
    public boolean verifierDelaiCandidature(LocalDate dateLimite) {

        return verifierDelaiCandidature(
                dateLimite,
                LocalDate.now(clock)
        );
    }

    public static boolean verifierDelaiCandidature(
            LocalDate dateLimite,
            LocalDate aujourdhui) {

        if (dateLimite == null) {
            return true;
        }

        if (aujourdhui == null) {
            throw new IllegalArgumentException(
                    "La date actuelle est obligatoire."
            );
        }

        return !aujourdhui.isAfter(dateLimite);
    }

    // 15. Valider les dates d'un projet
    public static void validerDatesProjet(
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateDebut == null || dateFin == null) {
            throw new RegleMetierException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (!dateFin.isAfter(dateDebut)) {
            throw new RegleMetierException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }
    }

    // 16. Calculer la progression des tâches
    public static int calculerProgression(List<Tache> taches) {

        if (taches == null || taches.isEmpty()) {
            return 0;
        }

        long faites = taches.stream()
                .filter(Objects::nonNull)
                .filter(Tache::isTerminee)
                .count();

        return (int) Math.round(
                faites * 100.0 / taches.size()
        );
    }

    // 17. Obtenir la date actuelle
    public LocalDate aujourdhui() {
        return LocalDate.now(clock);
    }
}
