
package com.devtec.stages.service;

import com.devtec.stages.dto.CandidatureDtos.CandidatureDto;
import com.devtec.stages.dto.CandidatureDtos.CandidatureInput;
import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.AccesRefuseException;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.*;
import com.devtec.stages.security.SecurityUtils;
import com.devtec.stages.security.UtilisateurConnecte;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final ProjetStageRepository projetRepository;
    private final CompetenceRepository competenceRepository;
    private final NiveauEtudesRepository niveauRepository;
    private final StagiaireRepository stagiaireRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ConventionStageRepository conventionRepository;
    private final GestionStagesService gestionStages;
    private final MailService mailService;
    private final EntityMapper mapper;

    // Constructeur : injection des dépendances
    public CandidatureService(
            CandidatureRepository candidatureRepository,
            ProjetStageRepository projetRepository,
            CompetenceRepository competenceRepository,
            NiveauEtudesRepository niveauRepository,
            StagiaireRepository stagiaireRepository,
            UtilisateurRepository utilisateurRepository,
            ConventionStageRepository conventionRepository,
            GestionStagesService gestionStages,
            MailService mailService,
            EntityMapper mapper) {

        this.candidatureRepository = candidatureRepository;
        this.projetRepository = projetRepository;
        this.competenceRepository = competenceRepository;
        this.niveauRepository = niveauRepository;
        this.stagiaireRepository = stagiaireRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.conventionRepository = conventionRepository;
        this.gestionStages = gestionStages;
        this.mailService = mailService;
        this.mapper = mapper;
    }

    // ================================================================
    // LECTURE
    // ================================================================

    /**
     * Liste les candidatures avec filtres et tri automatique.
     */
    @Transactional(readOnly = true)
    public List<CandidatureDto> lister(
            List<Long> projetIds,
            Niveau niveau,
            StatutCandidature statut) {

        UtilisateurConnecte u = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() ->
                        new AccesRefuseException("Authentification requise."));

        List<Candidature> liste =
                (projetIds == null || projetIds.isEmpty())
                        ? candidatureRepository.findAll()
                        : candidatureRepository.findByProjetIdIn(projetIds);

        if (u.role() == Role.MENTOR) {
            liste = liste.stream()
                    .filter(c -> c.getProjet().getMentor() != null
                            && c.getProjet().getMentor().getId()
                            .equals(u.utilisateurId()))
                    .toList();
        }

        liste = GestionStagesService.filtrerParNiveau(liste, niveau);

        if (statut != null) {
            liste = liste.stream()
                    .filter(c -> c.getStatut() == statut)
                    .toList();
        }

        return gestionStages.trierCandidatures(liste)
                .stream()
                .map(mapper::toCandidatureDto)
                .toList();
    }

    /**
     * Classement automatique des candidatures d'un projet.
     */
    @Transactional(readOnly = true)
    public List<CandidatureDto> trierPourProjet(Long projetId) {

        ProjetStage p = projetRepository.findById(projetId)
                .orElseThrow(() ->
                        RessourceIntrouvableException.de("Projet", projetId));

        return gestionStages.trierCandidatures(p)
                .stream()
                .map(mapper::toCandidatureDto)
                .toList();
    }

    /**
     * Candidatures de l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public List<CandidatureDto> mesCandidatures() {

        UtilisateurConnecte u = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() ->
                        new AccesRefuseException("Authentification requise."));

        String email = utilisateurRepository.findById(u.utilisateurId())
                .map(Utilisateur::getEmail)
                .orElse("");

        return candidatureRepository
                .findByEmailIgnoreCaseOrderByDateCandidatureDesc(email)
                .stream()
                .map(mapper::toCandidatureDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidatureDto detail(Long id) {
        return mapper.toCandidatureDto(trouver(id));
    }

    // ================================================================
    // DÉPÔT DE CANDIDATURE
    // ================================================================

    public CandidatureDto soumettre(CandidatureInput in) {

        ProjetStage projet = projetRepository.findById(in.projetId())
                .orElseThrow(() ->
                        RessourceIntrouvableException.de("Projet", in.projetId()));

        if (!projet.isPublie()) {
            throw new RegleMetierException(
                    "Ce projet n'est pas ouvert aux candidatures.");
        }

        if (!gestionStages.verifierDelaiCandidature(projet.getDateLimite())) {
            throw new RegleMetierException(
                    "La date limite de candidature est dépassée.");
        }

        String email = in.email().trim();

        if (candidatureRepository.existsByEmailIgnoreCaseAndProjetId(
                email, projet.getId())) {

            throw RegleMetierException.conflit(
                    "Vous avez déjà postulé à ce projet avec cette adresse e-mail.");
        }

        NiveauEtudes niveau = niveauRepository.findByNiveau(in.niveau())
                .orElseThrow(() ->
                        RessourceIntrouvableException.de(
                                "Niveau d'études", in.niveau()));

        List<Competence> competences = new ArrayList<>();

        for (Long cid : new LinkedHashSet<>(in.competenceIds())) {
            competences.add(
                    competenceRepository.findById(cid)
                            .orElseThrow(() ->
                                    RessourceIntrouvableException.de(
                                            "Compétence", cid))
            );
        }

        Candidature c = new Candidature();

        c.setNomCandidate(in.nomCandidate().trim());
        c.setPrenom(in.prenom().trim());
        c.setAdresse(in.adresse().trim());
        c.setEmail(email);
        c.setTelephone(in.telephone().trim());
        c.setNiveauEtudes(niveau);
        c.setCompetences(competences);
        c.setCvNom(in.cvNom());
        c.setProjet(projet);
        c.setDateCandidature(gestionStages.aujourdhui());
        c.setStatut(StatutCandidature.EN_ATTENTE);

        return mapper.toCandidatureDto(candidatureRepository.save(c));
    }

    // ================================================================
    // DÉCISION DU RH
    // ================================================================

    /**
     * Change le statut selon la décision demandée.
     */
    public CandidatureDto changerStatut(
            Long id,
            StatutCandidature statut) {

        return switch (statut) {
            case ACCEPTEE -> accepterCandidature(id);
            case REFUSEE -> refuserCandidature(id);
            case EN_ATTENTE -> remettreEnAttente(id);
        };
    }

    /**
     * Accepte une candidature :
     * 1. Vérification de la candidature.
     * 2. Changement du statut.
     * 3. Création ou rattachement du stagiaire.
     * 4. Envoi automatique d'un email au candidat.
     */
    public CandidatureDto accepterCandidature(Long id) {

        // 1. Rechercher la candidature
        Candidature c = trouver(id);

        // 2. Vérifier que la candidature est en attente
        verifierEnAttente(c);

        // 3. Changer le statut
        c.setStatut(StatutCandidature.ACCEPTEE);

        // 4. Créer ou rattacher le stagiaire
        creerOuRattacherStagiaire(c);

        // 5. Envoyer l'email réel au candidat
        mailService.envoyerAcceptation(
                c.getEmail(),
                c.getPrenom(),
                c.getProjet().getTitre()
        );

        // 6. Retourner la candidature
        return mapper.toCandidatureDto(c);
    }

    /**
     * Refuse une candidature.
     * L'email de refus reste simulé pour le moment.
     */
    public CandidatureDto refuserCandidature(Long id) {

        Candidature c = trouver(id);

        verifierEnAttente(c);

        c.setStatut(StatutCandidature.REFUSEE);

        mailService.envoyerRefus(
                c.getEmail(),
                c.getPrenom(),
                c.getProjet().getTitre()
        );

        return mapper.toCandidatureDto(c);
    }

    /**
     * Remet une candidature en attente.
     */
    private CandidatureDto remettreEnAttente(Long id) {

        Candidature c = trouver(id);

        if (conventionRepository.existsByCandidatureId(id)) {
            throw RegleMetierException.conflit(
                    "Une convention a déjà été générée pour cette candidature.");
        }

        c.setStatut(StatutCandidature.EN_ATTENTE);

        return mapper.toCandidatureDto(c);
    }

    // ================================================================
    // UTILITAIRES
    // ================================================================

    /**
     * Recherche une candidature par son ID.
     */
    private Candidature trouver(Long id) {

        return candidatureRepository.findById(id)
                .orElseThrow(() ->
                        RessourceIntrouvableException.de("Candidature", id));
    }

    /**
     * Vérifie que la candidature est encore en attente.
     */
    private static void verifierEnAttente(Candidature c) {

        if (c.getStatut() != StatutCandidature.EN_ATTENTE) {
            throw RegleMetierException.conflit(
                    "Cette candidature a déjà été traitée.");
        }
    }

    /**
     * Crée un stagiaire ou rattache un stagiaire existant.
     */
    private void creerOuRattacherStagiaire(Candidature c) {

        // Éviter de créer deux stagiaires pour la même candidature
        if (stagiaireRepository.findByCandidatureId(c.getId()).isPresent()) {
            return;
        }

        // Chercher un stagiaire existant avec le même email
        Stagiaire s = stagiaireRepository
                .findFirstByEmailIgnoreCase(c.getEmail())
                .filter(x -> x.getCandidature() == null)
                .orElseGet(() ->
                        new Stagiaire(
                                c.getNomCandidate(),
                                c.getPrenom(),
                                c.getAdresse(),
                                c.getEmail(),
                                c.getTelephone()
                        )
                );

        s.setNiveauEtudes(c.getNiveauEtudes());
        s.setCandidature(c);

        stagiaireRepository.save(s);
    }
}
