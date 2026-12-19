package com.devtec.stages.service;

import com.devtec.stages.dto.ReferentielDtos.CompetenceDto;
import com.devtec.stages.dto.ReferentielDtos.CompetenceInput;
import com.devtec.stages.dto.ReferentielDtos.NiveauEtudesDto;
import com.devtec.stages.entity.Competence;
import com.devtec.stages.entity.NiveauEtudes;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.CompetenceRepository;
import com.devtec.stages.repository.NiveauEtudesRepository;
import com.devtec.stages.repository.ProjetStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Référentiels gérés par le RH : compétences et niveaux d'études. */
@Service
@Transactional
public class ReferentielService {

    private final CompetenceRepository competenceRepository;
    private final NiveauEtudesRepository niveauRepository;
    private final ProjetStageRepository projetRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntityMapper mapper;

    public ReferentielService(CompetenceRepository competenceRepository, NiveauEtudesRepository niveauRepository,
                              ProjetStageRepository projetRepository, CandidatureRepository candidatureRepository,
                              EntityMapper mapper) {
        this.competenceRepository = competenceRepository;
        this.niveauRepository = niveauRepository;
        this.projetRepository = projetRepository;
        this.candidatureRepository = candidatureRepository;
        this.mapper = mapper;
    }

    // ------------------------------------------------------------------ compétences

    @Transactional(readOnly = true)
    public List<CompetenceDto> listerCompetences() {
        return competenceRepository.findAllByOrderByIdAsc().stream().map(mapper::toCompetenceDto).toList();
    }

    public CompetenceDto creerCompetence(CompetenceInput in) {
        String libelle = in.libelle().trim();
        if (competenceRepository.existsByLibelleIgnoreCase(libelle)) {
            throw RegleMetierException.conflit("La compétence « " + libelle + " » existe déjà.");
        }
        return mapper.toCompetenceDto(competenceRepository.save(new Competence(libelle)));
    }

    public CompetenceDto modifierCompetence(Long id, CompetenceInput in) {
        Competence c = competenceRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Compétence", id));
        String libelle = in.libelle().trim();
        competenceRepository.findByLibelleIgnoreCase(libelle)
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> { throw RegleMetierException.conflit("La compétence « " + libelle + " » existe déjà."); });
        c.setLibelle(libelle);
        return mapper.toCompetenceDto(c);
    }

    public void supprimerCompetence(Long id) {
        Competence c = competenceRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Compétence", id));
        if (projetRepository.countUtilisationsCompetence(id) > 0 || candidatureRepository.countUtilisationsCompetence(id) > 0) {
            throw RegleMetierException.conflit("Cette compétence est utilisée par un projet ou une candidature : suppression impossible.");
        }
        competenceRepository.delete(c);
    }

    // ------------------------------------------------------------------ niveaux d'études

    @Transactional(readOnly = true)
    public List<NiveauEtudesDto> listerNiveaux() {
        return niveauRepository.findAllByOrderByIdAsc().stream().map(mapper::toNiveauDto).toList();
    }

    /** Les niveaux possibles sont fixés par l'énoncé (LICENCE, MASTERE, INGENIEUR) : on ne peut que (ré)activer l'un d'eux. */
    public NiveauEtudesDto creerNiveau(Niveau niveau) {
        if (niveauRepository.findByNiveau(niveau).isPresent()) {
            throw RegleMetierException.conflit("Ce niveau d'études existe déjà.");
        }
        return mapper.toNiveauDto(niveauRepository.save(new NiveauEtudes(niveau)));
    }

    public void supprimerNiveau(Long id) {
        NiveauEtudes n = niveauRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Niveau d'études", id));
        if (projetRepository.countUtilisationsNiveau(id) > 0 || candidatureRepository.countByNiveauEtudesId(id) > 0) {
            throw RegleMetierException.conflit("Ce niveau d'études est utilisé : suppression impossible.");
        }
        niveauRepository.delete(n);
    }
}
