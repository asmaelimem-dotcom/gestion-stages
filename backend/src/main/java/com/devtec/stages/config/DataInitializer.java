package com.devtec.stages.config;

import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;


//@component : pour spring cest une classe tu peut faire objet Bean
@Component
//data initializer ye5dem ken dans un envir dev ou test no automatique 
@Profile({"dev", "test"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    // les mqp sont enregistrer sous forme hash bycript pour securite . on ne peut pas recuperer le mdp originale men hash 
    static final String HASH_ADMIN = "$2a$10$uW65Cjd9e7MRAgPUiuALfetGOnC3jodGKK.qAxgsXzhAZbepfAIGm";
    static final String HASH_RH = "$2a$10$2oPPSJEvkdSoXmaav9Qwn.hRbfVuB6NnFdZHFLTxFRzwLKxwMeoy6";
    static final String HASH_MENTOR = "$2a$10$kPv.RKjOw7xa7ubVqSsyCudoAwocT1JUI.rM2p.AxTrlN081kPjta";
    static final String HASH_STAGIAIRE = "$2a$10$Fw4pJBo4gU/w4XP8S2PEv.Et3yd4QtmdL7PCr2oPZnbl94pk0Z9Ie";
    //Repository : la couche qui inter avec la bd  chaque repository responsable sur type de données 
    private final UtilisateurRepository utilisateurRepository;
    private final CompteRepository compteRepository;
    private final CompetenceRepository competenceRepository;
    private final NiveauEtudesRepository niveauRepository;
    private final ProjetStageRepository projetRepository;
    private final CandidatureRepository candidatureRepository;
    private final ConventionStageRepository conventionRepository;
//Injection par constructeur
    public DataInitializer(UtilisateurRepository utilisateurRepository, CompteRepository compteRepository,
                           CompetenceRepository competenceRepository, NiveauEtudesRepository niveauRepository,
                           ProjetStageRepository projetRepository, CandidatureRepository candidatureRepository,
                           ConventionStageRepository conventionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.compteRepository = compteRepository;
        this.competenceRepository = competenceRepository;
        this.niveauRepository = niveauRepository;
        this.projetRepository = projetRepository;
        this.candidatureRepository = candidatureRepository;
        this.conventionRepository = conventionRepository;
    }

    @Override //reinplementer la methode 
    @Transactional //les operation database dans run()
    // lorquee lexecution de prog spring lappel automatiquement 
    public void run(String... args) {
        if (compteRepository.count() > 0) {
            log.info("Données déjà présentes : chargement des données de démo ignoré.");
            return;
        }

        // ---------------------------------------------------------------- 1. Personnes (ids 1 à 6)
        Administrateur admin = utilisateurRepository.save(new Administrateur("Ayari", "Sami", "Tunis", "admin@devtec.com", "+216 70 000 001"));
        AgentRH rh1 = utilisateurRepository.save(new AgentRH("Mejri", "Hela", "Sfax", "rh@devtec.com", "+216 70 000 002"));
        AgentRH rh2 = utilisateurRepository.save(new AgentRH("Kallel", "Amine", "Sfax", "a.kallel@devtec.com", "+216 70 000 003"));
        Mentor karim = utilisateurRepository.save(new Mentor("Ben Salah", "Karim", "Sfax", "k.bensalah@devtec.com", "+216 22 100 200", "Développement back-end et mobile"));
        Mentor ines = utilisateurRepository.save(new Mentor("Trabelsi", "Ines", "Ariana", "i.trabelsi@devtec.com", "+216 22 300 400", "Data & IA"));
        Mentor youssef = utilisateurRepository.save(new Mentor("Gharbi", "Youssef", "Sousse", "y.gharbi@devtec.com", "+216 22 500 600", "Front-end & UX"));

        // ---------------------------------------------------------------- 2. Référentiels
        //LinkedHashMap: t7afedh 3la ordre d'insertion
        Map<String, Competence> c = new LinkedHashMap<>();
        for (String lib : List.of("Java", "Spring Boot", "React", "TypeScript", "SQL", "Docker", "Python",
                "Machine Learning", "UX Design", "DevOps", "Angular", "Tests unitaires",
                "Développement mobile", "API REST", "Oracle")) {
            c.put(lib, competenceRepository.save(new Competence(lib)));
        }
        Map<Niveau, NiveauEtudes> n = new EnumMap<>(Niveau.class);
        for (Niveau niv : Niveau.values()) n.put(niv, niveauRepository.save(new NiveauEtudes(niv)));

        // ---------------------------------------------------------------- 3. Projets (+ tâches par composition)
        ProjetStage p1 = projet("Plateforme de gestion RH en microservices",
                "Concevoir des microservices Spring Boot pour la gestion des congés et de la paie.",
                "2027-02-01", "2027-06-30", karim, true, "2027-01-15",
                List.of("Concevoir l'architecture microservices", "Sécuriser l'API avec JWT", "Déployer avec Docker"),
                Set.of(n.get(Niveau.MASTERE), n.get(Niveau.INGENIEUR)));
        p1.ajouterCompetence(c.get("Java"), 5);
        p1.ajouterCompetence(c.get("Spring Boot"), 5);
        p1.ajouterCompetence(c.get("Docker"), 3);
        p1.ajouterCompetence(c.get("SQL"), 2);
        taches(p1, new String[]{"Étude de l'existant", "Modélisation UML", "Service d'authentification", "Conteneurisation"}, 2);
        p1 = projetRepository.save(p1);

        ProjetStage p2 = projet("Détection d'anomalies par Machine Learning",
                "Analyser des flux de transactions et détecter les comportements suspects.",
                "2027-02-15", "2027-07-15", ines, true, "2027-01-31",
                List.of("Préparer le jeu de données", "Entraîner et comparer des modèles", "Exposer le modèle via une API"),
                Set.of(n.get(Niveau.MASTERE), n.get(Niveau.INGENIEUR)));
        p2.ajouterCompetence(c.get("Python"), 5);
        p2.ajouterCompetence(c.get("Machine Learning"), 5);
        p2.ajouterCompetence(c.get("SQL"), 2);
        taches(p2, new String[]{"Collecte des données", "Nettoyage", "Modélisation"}, 1);
        p2 = projetRepository.save(p2);

        ProjetStage p3 = projet("Refonte du portail client en React",
                "Moderniser l'interface du portail client avec React et TypeScript.",
                "2026-07-01", "2026-09-30", youssef, true, "2026-06-15",
                List.of("Audit UX", "Design system", "Migration progressive des écrans"),
                Set.of(n.get(Niveau.LICENCE), n.get(Niveau.MASTERE)));
        p3.ajouterCompetence(c.get("React"), 5);
        p3.ajouterCompetence(c.get("TypeScript"), 4);
        p3.ajouterCompetence(c.get("UX Design"), 3);
        taches(p3, new String[]{"Audit UX", "Maquettes", "Composants de base", "Pages profil"}, 3);
        p3 = projetRepository.save(p3);

        ProjetStage p4 = projet("Pipeline CI/CD et observabilité",
                "Mettre en place une chaîne d'intégration continue et des tableaux de bord de supervision.",
                "2027-03-01", "2027-06-30", karim, false, null,
                List.of("Automatiser les builds", "Mettre en place la supervision"),
                Set.of(n.get(Niveau.LICENCE), n.get(Niveau.INGENIEUR)));
        p4.ajouterCompetence(c.get("DevOps"), 5);
        p4.ajouterCompetence(c.get("Docker"), 4);
        p4.ajouterCompetence(c.get("Tests unitaires"), 2);
        p4 = projetRepository.save(p4);

        // Projet de l'Annexe 1 de l'énoncé
        ProjetStage p5 = projet("Développement d'une application mobile",
                "Créer une application mobile conviviale, sécurisée et multiplateforme (Android/iOS).",
                "2026-06-01", "2026-09-30", karim, true, "2026-05-15",
                List.of("Créer une application mobile conviviale", "Implémenter des fonctionnalités clés (connexion sécurisée, notifications en temps réel)",
                        "Assurer la compatibilité multiplateforme (iOS et Android)"),
                Set.of(n.get(Niveau.LICENCE), n.get(Niveau.INGENIEUR)));
        p5.ajouterCompetence(c.get("Développement mobile"), 5);
        p5.ajouterCompetence(c.get("UX Design"), 4);
        p5.ajouterCompetence(c.get("API REST"), 3);
        taches(p5, new String[]{"Créer des maquettes", "Valider le design avec les parties prenantes",
                "Implémenter les écrans principaux", "Ajouter les animations et transitions",
                "Configurer l'API pour les données utilisateur", "Mettre en place le système de notifications",
                "Effectuer des tests unitaires", "Corriger les bugs identifiés",
                "Déployer l'application sur les stores", "Rédiger le guide utilisateur"}, 5);
        p5 = projetRepository.save(p5);

        // ---------------------------------------------------------------- 4. Candidatures (8, statuts variés)
        candidature("Amira", "Haddad", "amira.haddad@mail.com", "La Marsa", "+216 55 000 001", n.get(Niveau.MASTERE), p1, StatutCandidature.EN_ATTENTE, "2026-11-10", c, "Java", "Spring Boot", "SQL");
        Candidature mehdi = candidature("Mehdi", "Jaziri", "mehdi.jaziri@mail.com", "Tunis", "+216 55 000 002", n.get(Niveau.INGENIEUR), p1, StatutCandidature.ACCEPTEE, "2026-11-05", c, "Java", "Spring Boot", "Docker", "SQL");
        candidature("Sarra", "Mansour", "sarra.mansour@mail.com", "Sfax", "+216 55 000 003", n.get(Niveau.LICENCE), p1, StatutCandidature.REFUSEE, "2026-11-02", c, "Java");
        candidature("Omar", "Belhaj", "omar.belhaj@mail.com", "Sousse", "+216 55 000 004", n.get(Niveau.MASTERE), p2, StatutCandidature.EN_ATTENTE, "2026-11-12", c, "Python", "Machine Learning");
        candidature("Lina", "Chaabane", "lina.chaabane@mail.com", "Ariana", "+216 55 000 005", n.get(Niveau.INGENIEUR), p2, StatutCandidature.EN_ATTENTE, "2026-11-14", c, "Python", "SQL");
        Candidature rami = candidature("Rami", "Kefi", "rami.kefi@mail.com", "Ben Arous", "+216 55 000 006", n.get(Niveau.LICENCE), p3, StatutCandidature.ACCEPTEE, "2026-05-20", c, "React", "TypeScript", "UX Design");
        candidature("Nour", "Sassi", "nour.sassi@mail.com", "Monastir", "+216 55 000 007", n.get(Niveau.MASTERE), p3, StatutCandidature.REFUSEE, "2026-05-25", c, "React", "TypeScript");
        Candidature sirine = candidature("Sirine", "Ben Amor", "stagiaire@devtec.com", "45 Avenue de la liberté, 3021 Sfax", "+216 55 000 008", n.get(Niveau.LICENCE), p5, StatutCandidature.ACCEPTEE, "2026-05-02", c, "Développement mobile", "UX Design", "API REST");

        // ---------------------------------------------------------------- 5. Stagiaires (ids 7 à 9)
        stagiaire(mehdi);
        stagiaire(rami);
        Stagiaire sSirine = stagiaire(sirine);

        // ---------------------------------------------------------------- 6. Comptes
        compteRepository.save(new Compte("admin@devtec.com", HASH_ADMIN, Role.ADMIN, admin));
        compteRepository.save(new Compte("rh@devtec.com", HASH_RH, Role.RESPONSABLE_RH, rh1));
        compteRepository.save(new Compte("rh2@devtec.com", HASH_RH, Role.RESPONSABLE_RH, rh2));
        compteRepository.save(new Compte("mentor@devtec.com", HASH_MENTOR, Role.MENTOR, karim));
        Compte compteInes = new Compte("ines.trabelsi@devtec.com", HASH_MENTOR, Role.MENTOR, ines);
        compteInes.setActif(false); // compte désactivé (démonstration de l'activation/désactivation)
        compteRepository.save(compteInes);
        compteRepository.save(new Compte("stagiaire@devtec.com", HASH_STAGIAIRE, Role.STAGIAIRE, sSirine));

        // ---------------------------------------------------------------- 7. Conventions (session juin 2026)
        conventionRepository.save(new ConventionStage("01-6-2026", LocalDate.parse("2026-05-25"), sirine));
        conventionRepository.save(new ConventionStage("02-6-2026", LocalDate.parse("2026-06-20"), rami));

        log.info("Données de démonstration chargées : {} comptes, {} projets, {} candidatures, {} conventions.",
                compteRepository.count(), projetRepository.count(), candidatureRepository.count(), conventionRepository.count());
    }

    // ------------------------------------------------------------------ fabriques

    private static ProjetStage projet(String titre, String description, String debut, String fin, Mentor mentor,
                                      boolean publie, String dateLimite, List<String> objectifs, Set<NiveauEtudes> niveaux) {
        ProjetStage p = new ProjetStage(titre, description, LocalDate.parse(debut), LocalDate.parse(fin));
        p.setMentor(mentor);
        p.setPublie(publie);
        p.setDateLimite(dateLimite == null ? null : LocalDate.parse(dateLimite));
        p.setListeObjectifs(objectifs);
        p.setNiveauxEtudes(new HashSet<>(niveaux));
        return p;
    }

    //Ajoute les tâches au projet ; les {@code nbTerminees} premières sont marquées terminées. 
    private static void taches(ProjetStage p, String[] libelles, int nbTerminees) {
        for (int i = 0; i < libelles.length; i++) p.ajouterTache(new Tache(libelles[i], i < nbTerminees));
    }

    private Candidature candidature(String prenom, String nom, String email, String adresse, String tel, NiveauEtudes niveau,
                                    ProjetStage projet, StatutCandidature statut, String date,
                                    Map<String, Competence> ref, String... competences) {
        Candidature c = new Candidature();
        c.setPrenom(prenom);
        c.setNomCandidate(nom);
        c.setEmail(email);
        c.setAdresse(adresse);
        c.setTelephone(tel);
        c.setNiveauEtudes(niveau);
        c.setProjet(projet);
        c.setStatut(statut);
        c.setDateCandidature(LocalDate.parse(date));
        c.setCvNom("CV_" + nom.replace(" ", "_") + ".pdf");
        c.setCompetences(new ArrayList<>(Arrays.stream(competences).map(ref::get).toList()));
        return candidatureRepository.save(c);
    }

    private Stagiaire stagiaire(Candidature c) {
        Stagiaire s = new Stagiaire(c.getNomCandidate(), c.getPrenom(), c.getAdresse(), c.getEmail(), c.getTelephone());
        s.setNiveauEtudes(c.getNiveauEtudes());
        s.setCandidature(c);
        return utilisateurRepository.save(s);
    }
}
