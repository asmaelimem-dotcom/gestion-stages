package com.devtec.stages.mapper;

import com.devtec.stages.dto.CandidatureDtos.CandidatureDto;
import com.devtec.stages.dto.CandidatureDtos.ConventionDto;
import com.devtec.stages.dto.PersonneDtos.CompteDto;
import com.devtec.stages.dto.ProjetDtos.CompetenceRequiseDto;
import com.devtec.stages.dto.ProjetDtos.ProjetDto;
import com.devtec.stages.dto.ProjetDtos.TacheDto;
import com.devtec.stages.dto.ReferentielDtos.CompetenceDto;
import com.devtec.stages.dto.ReferentielDtos.NiveauEtudesDto;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.entity.*;
import com.devtec.stages.service.GestionStagesService;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Conversion ENTITÉ → DTO (objet JSON envoyé au front).
 * On n'expose jamais directement les entités JPA : on contrôle ainsi les champs envoyés
 * (jamais le mot de passe) et on évite les boucles infinies entre associations.
 * C'est ici que l'attribut dérivé /score est calculé.
 */
@Component
public class EntityMapper {

    private final GestionStagesService gestionStages;

    public EntityMapper(GestionStagesService gestionStages) {
        this.gestionStages = gestionStages;
    }

    public UtilisateurDto toUtilisateurDto(Utilisateur u) {
        if (u == null) return null;
        Object reel = Hibernate.unproxy(u); // récupère le vrai sous-type derrière un éventuel proxy
        String specialite = reel instanceof Mentor m ? m.getSpecialite() : null;
        var niveau = reel instanceof Stagiaire s && s.getNiveauEtudes() != null ? s.getNiveauEtudes().getNiveau() : null;
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(), u.getAdresse(), u.getEmail(), u.getTelephone(),
                specialite, niveau);
    }

    public CompteDto toCompteDto(Compte c) {
        return new CompteDto(c.getId(), c.getLogin(), c.getRole(), c.isActif(), toUtilisateurDto(c.getUtilisateur()));
    }

    public CompetenceDto toCompetenceDto(Competence c) {
        return new CompetenceDto(c.getId(), c.getLibelle());
    }

    public NiveauEtudesDto toNiveauDto(NiveauEtudes n) {
        return n == null ? null : new NiveauEtudesDto(n.getId(), n.getNiveau());
    }

    public TacheDto toTacheDto(Tache t) {
        return new TacheDto(t.getId(), t.getLibelle(), t.isTerminee(), t.getProjet().getId());
    }

    public ProjetDto toProjetDto(ProjetStage p) {
        List<NiveauEtudesDto> niveaux = p.getNiveauxEtudes().stream()
                .sorted(Comparator.comparing(NiveauEtudes::getNiveau))
                .map(this::toNiveauDto).toList();
        List<CompetenceRequiseDto> comps = p.getCompetencesRequises().stream()
                .map(cp -> new CompetenceRequiseDto(toCompetenceDto(cp.getCompetence()), cp.getPoids())).toList();
        return new ProjetDto(p.getId(), p.getTitre(), p.getDescription(), p.getDateDebut(), p.getDateFin(),
                p.getDuree(), p.getListeObjectifs(), niveaux, comps, toUtilisateurDto(p.getMentor()),
                p.getTaches().stream().map(this::toTacheDto).toList(), p.isPublie(), p.getDateLimite());
    }

    public CandidatureDto toCandidatureDto(Candidature c) {
        return new CandidatureDto(c.getId(), c.getNomCandidate(), c.getPrenom(), c.getAdresse(), c.getEmail(),
                c.getTelephone(), c.getDateCandidature(), c.getStatut(),
                gestionStages.calculerScore(c),               // attribut dérivé /score
                toNiveauDto(c.getNiveauEtudes()),
                c.getCompetences().stream().map(this::toCompetenceDto).toList(),
                c.getCvNom(), toProjetDto(c.getProjet()));
    }

    public ConventionDto toConventionDto(ConventionStage conv) {
        if (conv == null) return null;
        Candidature cand = conv.getCandidature();
        ProjetStage projet = cand.getProjet();
        return new ConventionDto(conv.getId(), conv.getNumero(), conv.getDateCreation(),
                toCandidatureDto(cand), toProjetDto(projet), toUtilisateurDto(projet.getMentor()));
    }
}
