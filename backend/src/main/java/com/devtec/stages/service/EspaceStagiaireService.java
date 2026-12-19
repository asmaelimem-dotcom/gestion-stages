package com.devtec.stages.service;

import com.devtec.stages.dto.CandidatureDtos.MonStageDto;
import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ConventionStage;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.Stagiaire;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.AccesRefuseException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.ConventionStageRepository;
import com.devtec.stages.repository.StagiaireRepository;
import com.devtec.stages.security.SecurityUtils;
import com.devtec.stages.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Espace STAGIAIRE : consulter son stage, son projet, ses tâches et sa convention. */
@Service
@Transactional(readOnly = true)
public class EspaceStagiaireService {

    private final StagiaireRepository stagiaireRepository;
    private final CandidatureRepository candidatureRepository;
    private final ConventionStageRepository conventionRepository;
    private final EntityMapper mapper;

    public EspaceStagiaireService(StagiaireRepository stagiaireRepository, CandidatureRepository candidatureRepository,
                                  ConventionStageRepository conventionRepository, EntityMapper mapper) {
        this.stagiaireRepository = stagiaireRepository;
        this.candidatureRepository = candidatureRepository;
        this.conventionRepository = conventionRepository;
        this.mapper = mapper;
    }

    public MonStageDto monStage() {
        UtilisateurConnecte u = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() -> new AccesRefuseException("Authentification requise."));
        Stagiaire s = stagiaireRepository.findById(u.utilisateurId())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun dossier stagiaire n'est associé à ce compte."));

        // La candidature du stage : celle liée au stagiaire, sinon la dernière acceptée à son e-mail.
        Candidature cand = s.getCandidature();
        if (cand == null) {
            cand = candidatureRepository.findByEmailIgnoreCaseOrderByDateCandidatureDesc(s.getEmail()).stream()
                    .filter(c -> c.getStatut() == StatutCandidature.ACCEPTEE).findFirst().orElse(null);
        }
        if (cand == null) {
            return new MonStageDto(mapper.toUtilisateurDto(s), null, null, null, null, 0);
        }
        ProjetStage projet = cand.getProjet();
        ConventionStage conv = conventionRepository.findByCandidatureId(cand.getId()).orElse(null);
        return new MonStageDto(mapper.toUtilisateurDto(s), mapper.toCandidatureDto(cand), mapper.toProjetDto(projet),
                mapper.toUtilisateurDto(projet.getMentor()), mapper.toConventionDto(conv),
                GestionStagesService.calculerProgression(projet.getTaches()));
    }
}
