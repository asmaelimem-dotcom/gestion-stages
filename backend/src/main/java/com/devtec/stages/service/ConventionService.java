package com.devtec.stages.service;

import com.devtec.stages.dto.CandidatureDtos.ConventionDto;
import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ConventionStage;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.Stagiaire;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.AccesRefuseException;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.ConventionStageRepository;
import com.devtec.stages.repository.StagiaireRepository;
import com.devtec.stages.security.SecurityUtils;
import com.devtec.stages.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/** Génération et consultation des conventions de stage (Annexe 2). */
@Service
@Transactional
public class ConventionService {

    private final ConventionStageRepository conventionRepository;
    private final CandidatureRepository candidatureRepository;
    private final StagiaireRepository stagiaireRepository;
    private final GestionStagesService gestionStages;
    private final EntityMapper mapper;

    public ConventionService(ConventionStageRepository conventionRepository, CandidatureRepository candidatureRepository,
                             StagiaireRepository stagiaireRepository, GestionStagesService gestionStages,
                             EntityMapper mapper) {
        this.conventionRepository = conventionRepository;
        this.candidatureRepository = candidatureRepository;
        this.stagiaireRepository = stagiaireRepository;
        this.gestionStages = gestionStages;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ConventionDto> lister() {
        return conventionRepository.findAllByOrderByIdAsc().stream().map(mapper::toConventionDto).toList();
    }

    /** RH/Admin : toutes ; Mentor : celles de ses projets ; Stagiaire : la sienne. */
    @Transactional(readOnly = true)
    public ConventionDto parNumero(String numero) {
        ConventionStage conv = conventionRepository.findByNumero(numero)
                .orElseThrow(() -> new RessourceIntrouvableException("Convention " + numero + " introuvable."));
        UtilisateurConnecte u = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() -> new AccesRefuseException("Authentification requise."));
        ProjetStage projet = conv.getCandidature().getProjet();
        boolean autorise = switch (u.role()) {
            case ADMIN, RESPONSABLE_RH -> true;
            case MENTOR -> projet.getMentor() != null && projet.getMentor().getId().equals(u.utilisateurId());
            case STAGIAIRE -> stagiaireRepository.findById(u.utilisateurId())
                    .map(Stagiaire::getCandidature)
                    .map(c -> Objects.equals(c.getId(), conv.getCandidature().getId()))
                    .orElse(false);
        };
        if (!autorise) throw new AccesRefuseException("Vous n'avez pas accès à cette convention.");
        return mapper.toConventionDto(conv);
    }

    /**
     * Génère la convention d'une candidature ACCEPTÉE.
     * Session de recrutement = mois de début du stage (janvier–mai → 1, juin–décembre → 6)
     * et année de début du stage ; le rang est le suivant dans cette session.
     */
    public ConventionDto generer(Long candidatureId) {
        Candidature cand = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> RessourceIntrouvableException.de("Candidature", candidatureId));
        if (cand.getStatut() != StatutCandidature.ACCEPTEE) {
            throw new RegleMetierException("La candidature doit être acceptée avant de générer la convention.");
        }
        if (conventionRepository.existsByCandidatureId(candidatureId)) {
            throw RegleMetierException.conflit("Une convention existe déjà pour ce candidat.");
        }
        var debut = cand.getProjet().getDateDebut();
        int mois = GestionStagesService.sessionRecrutement(debut);
        String numero = gestionStages.genererNumeroConvention(mois, debut.getYear());
        ConventionStage conv = new ConventionStage(numero, gestionStages.aujourdhui(), cand);
        return mapper.toConventionDto(conventionRepository.save(conv));
    }
}
